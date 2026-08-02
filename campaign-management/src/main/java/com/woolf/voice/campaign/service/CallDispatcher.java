package com.woolf.voice.campaign.service;

import com.woolf.voice.campaign.domain.Campaign;
import com.woolf.voice.campaign.domain.Lead;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Sends due campaign leads to calling-service for outbound dialing. */
@Component
public class CallDispatcher {
  private final RestClient client;
  private final boolean enabled;

  /** Builds a calling-service client and supports disabled dispatch for local development. */
  public CallDispatcher(
      @Value("${calling-service.base-url}") String url,
      @Value("${calling-service.enabled}") boolean enabled) {
    this.client = RestClient.builder().baseUrl(url).build();
    this.enabled = enabled;
  }

  /** Posts an outbound-call request when dispatching is enabled for this environment. */
  public void dispatch(Campaign campaign, Lead lead) {
    if (!enabled) {
      return;
    }
    client
        .post()
        .uri("/api/v1/calls/outbound")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            new OutboundCall(
                campaign.getId(),
                lead.getId(),
                campaign.getAgentId(),
                campaign.getCallerPhoneNumber(),
                lead.getPhoneNumber()))
        .retrieve()
        .toBodilessEntity();
  }

  /** Carries the exact payload expected by calling-service for starting one outbound call. */
  public record OutboundCall(
      String campaignId,
      String leadId,
      String agentId,
      String fromPhoneNumber,
      String toPhoneNumber) {}
}
