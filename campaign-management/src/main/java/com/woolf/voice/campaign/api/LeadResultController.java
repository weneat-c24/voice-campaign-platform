package com.woolf.voice.campaign.api;
import com.woolf.voice.campaign.domain.LeadStatus; import com.woolf.voice.campaign.service.CampaignService; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/leads") public class LeadResultController {private final CampaignService service;public LeadResultController(CampaignService s){service=s;}@PostMapping("/{id}/call-result") public void result(@PathVariable String id,@RequestBody Result r){service.recordResult(id,LeadStatus.valueOf(r.status()));}public record Result(String status){}}
