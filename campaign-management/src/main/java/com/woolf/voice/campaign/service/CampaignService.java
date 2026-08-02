package com.woolf.voice.campaign.service;

import com.woolf.voice.campaign.api.Requests.AddLead;
import com.woolf.voice.campaign.api.Requests.CreateCampaign;
import com.woolf.voice.campaign.domain.Campaign;
import com.woolf.voice.campaign.domain.CampaignStatus;
import com.woolf.voice.campaign.domain.Lead;
import com.woolf.voice.campaign.domain.LeadStatus;
import com.woolf.voice.campaign.repository.CampaignRepository;
import com.woolf.voice.campaign.repository.LeadRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Centralizes campaign creation, lead scheduling, retry handling, and analytics calculations. */
@Service
public class CampaignService {
  private final CampaignRepository campaigns;
  private final LeadRepository leads;
  private final RetryQueue queue;

  /** Injects repositories and queue so campaign workflows remain coordinated in one place. */
  public CampaignService(CampaignRepository campaigns, LeadRepository leads, RetryQueue queue) {
    this.campaigns = campaigns;
    this.leads = leads;
    this.queue = queue;
  }

  /** Validates date ordering, maps request fields, and persists a draft campaign. */
  public Campaign create(CreateCampaign request) {
    if (request.endDate().isBefore(request.startDate())) {
      throw new IllegalArgumentException("endDate must not precede startDate");
    }
    Campaign campaign = new Campaign();
    campaign.setName(request.name());
    campaign.setAgentId(request.agentId());
    campaign.setCallerPhoneNumber(request.callerPhoneNumber());
    campaign.setStartDate(request.startDate());
    campaign.setEndDate(request.endDate());
    campaign.setDailyStartTime(request.dailyStartTime());
    campaign.setDailyEndTime(request.dailyEndTime());
    campaign.setTimezone(request.timezone());
    campaign.setRetryPolicy(request.retryPolicy());
    return campaigns.save(campaign);
  }

  /** Marks a campaign active so scheduled lead dispatch becomes eligible. */
  public Campaign activate(String id) {
    Campaign campaign = get(id);
    campaign.setStatus(CampaignStatus.ACTIVE);
    return campaigns.save(campaign);
  }

  /** Loads a campaign or fails fast with a client-readable message when the id is unknown. */
  public Campaign get(String id) {
    return campaigns
        .findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Campaign not found: " + id));
  }

  /** Adds a lead, schedules its first attempt immediately, and returns the persisted state. */
  public Lead addLead(String campaignId, AddLead request) {
    Campaign campaign = get(campaignId);
    Lead lead = new Lead();
    lead.setCampaignId(campaign.getId());
    lead.setPhoneNumber(request.phoneNumber());
    lead.setName(request.name());
    lead.setAttributes(request.attributes() == null ? Map.of() : request.attributes());
    lead.setNextAttemptAt(Instant.now());
    lead = leads.save(lead);
    queue.schedule(lead.getId(), lead.getNextAttemptAt());
    return lead;
  }

  /** Moves a queued lead into DIALING and increments attempts immediately before dispatch. */
  public Optional<Lead> markDialing(String id) {
    return leads
        .findById(id)
        .map(
            lead -> {
              lead.setStatus(LeadStatus.DIALING);
              lead.setAttempts(lead.getAttempts() + 1);
              lead.setLastAttemptAt(Instant.now());
              return leads.save(lead);
            });
  }

  /** Applies a call result and either schedules a retry or writes a terminal lead state. */
  public void recordResult(String id, LeadStatus result) {
    leads
        .findById(id)
        .ifPresent(
            lead -> {
              Campaign campaign = get(lead.getCampaignId());
              lead.setStatus(result);
              if (isRetryable(result) && lead.getAttempts() < campaign.getRetryPolicy().maxAttempts()) {
                lead.setStatus(LeadStatus.PENDING);
                lead.setNextAttemptAt(
                    Instant.now().plus(campaign.getRetryPolicy().delayForAttempt(lead.getAttempts())));
                queue.schedule(lead.getId(), lead.getNextAttemptAt());
              } else if (isRetryable(result)) {
                lead.setStatus(LeadStatus.EXHAUSTED);
              }
              leads.save(lead);
            });
  }

  /** Keeps retryable-result checks consistent between retry scheduling and exhaustion handling. */
  private boolean isRetryable(LeadStatus result) {
    return result == LeadStatus.NO_ANSWER || result == LeadStatus.FAILED;
  }

  /** Aggregates lead counts for lightweight campaign analytics responses. */
  public CampaignAnalytics analytics(String id) {
    List<Lead> all = leads.findByCampaignId(id);
    return new CampaignAnalytics(
        all.size(),
        all.stream().filter(lead -> lead.getAttempts() > 0).count(),
        all.stream().filter(lead -> lead.getStatus() == LeadStatus.ANSWERED).count(),
        all.stream().filter(lead -> lead.getStatus() == LeadStatus.NO_ANSWER).count(),
        all.stream().filter(lead -> lead.getStatus() == LeadStatus.PENDING).count());
  }

  /** Returns a compact analytics summary derived from current lead records. */
  public record CampaignAnalytics(
      long totalLeads, long attempted, long answered, long noAnswer, long pending) {}
}
