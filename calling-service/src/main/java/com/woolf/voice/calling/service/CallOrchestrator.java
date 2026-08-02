package com.woolf.voice.calling.service;

import com.woolf.voice.calling.domain.CallStatus;
import com.woolf.voice.calling.domain.LiveCallSession;
import com.woolf.voice.calling.provider.AgentManagementClient;
import com.woolf.voice.calling.provider.AgentSnapshot;
import com.woolf.voice.calling.provider.AiConversationProvider.ConversationBootstrap;
import com.woolf.voice.calling.provider.AiProviderRouter;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Owns the end-to-end lifecycle for a live call across agent, AI, telephony, and campaign updates. */
@Service
public class CallOrchestrator {
  private final LiveSessionStore sessions;
  private final ExotelGateway exotel;
  private final CampaignResultNotifier notifier;
  private final AgentManagementClient agentClient;
  private final AiProviderRouter providerRouter;

  /** Injects every integration needed to start calls and reconcile provider callbacks. */
  public CallOrchestrator(
      LiveSessionStore sessions,
      ExotelGateway exotel,
      CampaignResultNotifier notifier,
      AgentManagementClient agentClient,
      AiProviderRouter providerRouter) {
    this.sessions = sessions;
    this.exotel = exotel;
    this.notifier = notifier;
    this.agentClient = agentClient;
    this.providerRouter = providerRouter;
  }

  /** Creates a session, boots the AI provider, dials Exotel, and stores session state in Redis. */
  public LiveCallSession start(OutboundCall request) {
    String sessionId = UUID.randomUUID().toString();
    AgentSnapshot agent = agentClient.getAgent(request.agentId());
    ConversationBootstrap ai = providerRouter.bootstrap(agent, sessionId);
    String providerCallId =
        exotel.initiate(request.fromPhoneNumber(), request.toPhoneNumber(), sessionId);
    Instant now = Instant.now();
    LiveCallSession session =
        new LiveCallSession(
            sessionId,
            providerCallId,
            request.campaignId(),
            request.leadId(),
            request.agentId(),
            request.fromPhoneNumber(),
            request.toPhoneNumber(),
            ai.provider(),
            ai.sessionReference(),
            CallStatus.INITIATED,
            now,
            now.plus(Duration.ofHours(3)));
    sessions.save(session);
    return session;
  }

  /** Reads live session state from Redis so callers can inspect the current call status. */
  public Optional<LiveCallSession> get(String sessionId) {
    return sessions.get(sessionId);
  }

  /** Applies a telephony callback status, persists the new state, and notifies campaign-management. */
  public Optional<LiveCallSession> update(String sessionId, String providerStatus) {
    return sessions
        .get(sessionId)
        .map(
            old -> {
              CallStatus status = mapStatus(providerStatus);
              LiveCallSession next =
                  new LiveCallSession(
                      old.sessionId(),
                      old.providerCallId(),
                      old.campaignId(),
                      old.leadId(),
                      old.agentId(),
                      old.fromPhoneNumber(),
                      old.toPhoneNumber(),
                      old.aiProvider(),
                      old.aiSessionReference(),
                      status,
                      old.startedAt(),
                      old.expiresAt());
              sessions.save(next);
              notifier.notify(next);
              return next;
            });
  }

  /** Converts Exotel status strings into the internal status enum used by campaign workflows. */
  private CallStatus mapStatus(String providerStatus) {
    return switch (providerStatus.toLowerCase(Locale.ROOT)) {
      case "ringing" -> CallStatus.RINGING;
      case "in-progress", "in_progress" -> CallStatus.IN_PROGRESS;
      case "completed", "terminal" -> CallStatus.COMPLETED;
      case "no-answer", "no_answer", "busy" -> CallStatus.NO_ANSWER;
      default -> CallStatus.FAILED;
    };
  }

  /** Carries the outbound dial request through the service layer without web annotations. */
  public record OutboundCall(
      String campaignId,
      String leadId,
      String agentId,
      String fromPhoneNumber,
      String toPhoneNumber) {}
}
