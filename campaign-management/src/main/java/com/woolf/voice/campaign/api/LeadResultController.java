package com.woolf.voice.campaign.api;

import com.woolf.voice.campaign.domain.LeadStatus;
import com.woolf.voice.campaign.service.CampaignService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Receives call outcomes from calling-service and applies them to campaign leads. */
@RestController
@RequestMapping("/api/v1/leads")
public class LeadResultController {
  private final CampaignService service;

  /** Injects campaign service so callback handling reuses retry and terminal-state rules. */
  public LeadResultController(CampaignService service) {
    this.service = service;
  }

  /** Records one provider call result for a lead and triggers retry scheduling when appropriate. */
  @PostMapping("/{id}/call-result")
  public void result(@PathVariable String id, @RequestBody Result result) {
    service.recordResult(id, LeadStatus.valueOf(result.status()));
  }

  /** Carries the normalized call status sent by calling-service. */
  public record Result(String status) {
  }
}
