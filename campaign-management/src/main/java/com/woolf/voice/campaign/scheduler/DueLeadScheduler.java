package com.woolf.voice.campaign.scheduler;

import com.woolf.voice.campaign.domain.Campaign;
import com.woolf.voice.campaign.repository.LeadRepository;
import com.woolf.voice.campaign.service.CallDispatcher;
import com.woolf.voice.campaign.service.CampaignService;
import com.woolf.voice.campaign.service.RetryQueue;
import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Polls the retry queue and dispatches leads that are due and inside their campaign window. */
@Component
public class DueLeadScheduler {
  private final RetryQueue queue;
  private final LeadRepository leads;
  private final CampaignService campaigns;
  private final CallDispatcher dispatcher;

  /** Injects queue, persistence, campaign rules, and dispatching as separate testable concerns. */
  public DueLeadScheduler(
      RetryQueue queue,
      LeadRepository leads,
      CampaignService campaigns,
      CallDispatcher dispatcher) {
    this.queue = queue;
    this.leads = leads;
    this.campaigns = campaigns;
    this.dispatcher = dispatcher;
  }

  /** Processes a bounded batch of due leads every poll interval to avoid unbounded scheduler work. */
  @Scheduled(fixedDelay = 15000)
  public void dispatchDueLeads() {
    Instant now = Instant.now();
    for (String id : queue.popDue(now, 50)) {
      leads
          .findById(id)
          .ifPresent(
              lead -> {
                Campaign campaign = campaigns.get(lead.getCampaignId());
                if (campaign.isCallableAt(Instant.now())) {
                  campaigns.markDialing(id).ifPresent(dialing -> dispatcher.dispatch(campaign, dialing));
                } else {
                  queue.schedule(id, Instant.now().plus(Duration.ofMinutes(15)));
                }
              });
    }
  }
}
