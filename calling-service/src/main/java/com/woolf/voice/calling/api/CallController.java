package com.woolf.voice.calling.api;

import com.woolf.voice.calling.domain.LiveCallSession;
import com.woolf.voice.calling.service.CallOrchestrator;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Exposes call lifecycle endpoints for campaign-management and Exotel callbacks. */
@RestController
@RequestMapping("/api/v1/calls")
public class CallController {
  private final CallOrchestrator calls;

  /** Injects call orchestration so the controller only translates HTTP input and output. */
  public CallController(CallOrchestrator calls) {
    this.calls = calls;
  }

  /** Starts an outbound call and returns the live session that tracks provider state. */
  @PostMapping("/outbound")
  public ResponseEntity<LiveCallSession> outbound(@RequestBody OutboundCallRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            calls.start(
                new CallOrchestrator.OutboundCall(
                    request.campaignId(),
                    request.leadId(),
                    request.agentId(),
                    request.fromPhoneNumber(),
                    request.toPhoneNumber())));
  }

  /** Reads a live call session so operators or services can inspect current state. */
  @GetMapping("/{sessionId}")
  public LiveCallSession get(@PathVariable String sessionId) {
    return calls
        .get(sessionId)
        .orElseThrow(() -> new IllegalArgumentException("Live call not found: " + sessionId));
  }

  /** Receives Exotel status callbacks and maps provider state back into the platform model. */
  @PostMapping("/exotel/status")
  public ResponseEntity<Void> callback(
      @RequestParam("CustomField") String sessionId, @RequestParam("Status") String status) {
    calls.update(sessionId, status);
    return ResponseEntity.ok().build();
  }

  /** Captures the data required to connect one campaign lead to one configured agent. */
  public record OutboundCallRequest(
      @NotBlank String campaignId,
      @NotBlank String leadId,
      @NotBlank String agentId,
      @NotBlank String fromPhoneNumber,
      @NotBlank String toPhoneNumber) {}
}
