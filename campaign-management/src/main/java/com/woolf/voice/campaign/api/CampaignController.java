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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/campaigns")
public class CampaignController {
    private final CampaignService service;
    private final LeadCsvImporter importer;

    public CampaignController(CampaignService service, LeadCsvImporter importer) {
        this.service = service;
        this.importer = importer;
    }

    @PostMapping
    public ResponseEntity<Campaign> create(@Valid @RequestBody CreateCampaign request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public Campaign get(@PathVariable String id) { return service.get(id); }

    @PostMapping("/{id}/activate")
    public Campaign activate(@PathVariable String id) { return service.activate(id); }

    @PostMapping("/{id}/leads")
    public ResponseEntity<Lead> addLead(@PathVariable String id, @Valid @RequestBody AddLead request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addLead(id, request));
    }

    @PostMapping(value = "/{id}/leads/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LeadCsvImporter.ImportResult importLeads(@PathVariable String id,
                                                     @RequestPart("file") MultipartFile file) throws IOException {
        return importer.importFile(id, file.getInputStream());
    }

    @GetMapping("/{id}/analytics")
    public CampaignService.CampaignAnalytics analytics(@PathVariable String id) {
        return service.analytics(id);
    }
}
