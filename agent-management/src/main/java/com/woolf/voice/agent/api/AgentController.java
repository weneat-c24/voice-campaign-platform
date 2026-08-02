package com.woolf.voice.agent.api;

import com.woolf.voice.agent.domain.AgentConfiguration;
import com.woolf.voice.agent.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes HTTP endpoints that let other services create, fetch, and activate AI agents. */
@RestController
@RequestMapping("/api/v1/agents")
public class AgentController {
  private final AgentService service;

  /** Injects the service layer so API code stays focused on request and response mapping. */
  public AgentController(AgentService service) {
    this.service = service;
  }

  /** Creates a new draft agent configuration after request validation succeeds. */
  @PostMapping
  public ResponseEntity<AgentConfiguration> create(@Valid @RequestBody CreateAgentRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
  }

  /** Returns a stored agent so callers can bootstrap conversations with its provider settings. */
  @GetMapping("/{id}")
  public AgentConfiguration get(@PathVariable String id) {
    return service.get(id);
  }

  /** Marks a configured agent active so campaigns can safely reference it for live calls. */
  @PostMapping("/{id}/activate")
  public AgentConfiguration activate(@PathVariable String id) {
    return service.activate(id);
  }
}
