package com.woolf.voice.calling.service;

import com.woolf.voice.calling.domain.CallStatus;
import com.woolf.voice.calling.domain.LiveCallSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Sends terminal call outcomes back to campaign-management so lead state stays synchronized. */
@Component
public class CampaignResultNotifier {
  private final boolean enabled;
  private final RestClient client;

  /** Builds a campaign-management client and supports disabling cross-service calls locally. */
  public CampaignResultNotifier(
      @Value("${campaign-service.enabled}") boolean enabled,
      @Value("${campaign-service.base-url}") String url) {
    this.enabled = enabled;
    this.client = RestClient.builder().baseUrl(url).build();
  }

  /** Notifies campaign-management only when a call reaches a terminal campaign-relevant status. */
  public void notify(LiveCallSession session) {
    if (enabled
        && (session.status() == CallStatus.COMPLETED
            || session.status() == CallStatus.FAILED
            || session.status() == CallStatus.NO_ANSWER)) {
      client
          .post()
          .uri("/api/v1/leads/{id}/call-result", session.leadId())
          .contentType(MediaType.APPLICATION_JSON)
          .body(new Result(session.status().name()))
          .retrieve()
          .toBodilessEntity();
    }
  }

  /** Serializes a lead result update in the shape expected by campaign-management. */
  public record Result(String status) {
  }
}
