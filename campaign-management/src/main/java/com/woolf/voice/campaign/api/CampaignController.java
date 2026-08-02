package com.woolf.voice.campaign.api;

import com.woolf.voice.campaign.api.Requests.AddLead;
import com.woolf.voice.campaign.api.Requests.CreateCampaign;
import com.woolf.voice.campaign.domain.Campaign;
import com.woolf.voice.campaign.domain.Lead;
import com.woolf.voice.campaign.service.CampaignService;
import com.woolf.voice.campaign.service.LeadCsvImporter;
import jakarta.validation.Valid;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Exposes campaign creation, activation, lead import, and analytics endpoints. */
@RestController
@RequestMapping("/api/v1/campaigns")
public class CampaignController {
  private final CampaignService service;
  private final LeadCsvImporter importer;

  /** Injects campaign business logic and CSV import logic while keeping HTTP code thin. */
  public CampaignController(CampaignService service, LeadCsvImporter importer) {
    this.service = service;
    this.importer = importer;
  }

  /** Creates a draft campaign from validated schedule, agent, caller, and retry settings. */
  @PostMapping
  public ResponseEntity<Campaign> create(@Valid @RequestBody CreateCampaign request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
  }

  /** Returns one campaign so clients can inspect configuration and lifecycle state. */
  @GetMapping("/{id}")
  public Campaign get(@PathVariable String id) {
    return service.get(id);
  }

  /** Activates a campaign so the scheduler can start dispatching due leads. */
  @PostMapping("/{id}/activate")
  public Campaign activate(@PathVariable String id) {
    return service.activate(id);
  }

  /** Adds a single lead and schedules its first attempt immediately. */
  @PostMapping("/{id}/leads")
  public ResponseEntity<Lead> addLead(@PathVariable String id, @Valid @RequestBody AddLead request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.addLead(id, request));
  }

  /** Imports leads from a multipart CSV file and reports accepted and rejected row counts. */
  @PostMapping(value = "/{id}/leads/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public LeadCsvImporter.ImportResult importLeads(
      @PathVariable String id, @RequestPart("file") MultipartFile file) throws IOException {
    return importer.importFile(id, file.getInputStream());
  }

  /** Returns simple campaign metrics calculated from persisted lead state. */
  @GetMapping("/{id}/analytics")
  public CampaignService.CampaignAnalytics analytics(@PathVariable String id) {
    return service.analytics(id);
  }
}
