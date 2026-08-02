package com.woolf.voice.calling.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AgentManagementClient {
    private final RestClient client;

    public AgentManagementClient(@Value("${agent-service.base-url}") String baseUrl) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    public AgentSnapshot getAgent(String agentId) {
        return client.get()
                .uri("/api/v1/agents/{id}", agentId)
                .retrieve()
                .body(AgentSnapshot.class);
    }
}
