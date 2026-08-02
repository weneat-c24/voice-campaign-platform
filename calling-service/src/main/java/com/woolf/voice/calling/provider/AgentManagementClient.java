package com.woolf.voice.calling.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Fetches agent snapshots from agent-management so calls use the latest active configuration. */
@Component
public class AgentManagementClient {
  private final RestClient client;

  /** Builds a REST client pinned to the configured agent-management base URL. */
  public AgentManagementClient(@Value("${agent-service.base-url}") String baseUrl) {
    this.client = RestClient.builder().baseUrl(baseUrl).build();
  }

  /** Retrieves the agent configuration needed to choose and bootstrap an AI provider. */
  public AgentSnapshot getAgent(String agentId) {
    return client.get().uri("/api/v1/agents/{id}", agentId).retrieve().body(AgentSnapshot.class);
  }
}
