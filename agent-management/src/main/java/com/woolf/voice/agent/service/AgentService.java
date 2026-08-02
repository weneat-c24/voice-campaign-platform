package com.woolf.voice.agent.service;

import com.woolf.voice.agent.api.CreateAgentRequest;
import com.woolf.voice.agent.domain.AgentConfiguration;
import com.woolf.voice.agent.domain.AgentStatus;
import com.woolf.voice.agent.repository.AgentRepository;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Coordinates agent persistence, activation, and cache population for downstream callers. */
@Service
public class AgentService {
  private final AgentRepository repository;

  /** Receives the repository dependency so business rules stay testable without web concerns. */
  public AgentService(AgentRepository repository) {
    this.repository = repository;
  }

  /** Converts a validated create request into a MongoDB document and refreshes the lookup cache. */
  @CachePut(value = "agent-config", key = "#result.id")
  @Transactional
  public AgentConfiguration create(CreateAgentRequest request) {
    AgentConfiguration agent = new AgentConfiguration();
    agent.setName(request.name());
    agent.setDescription(request.description());
    agent.setProvider(request.provider());
    agent.setSystemPrompt(request.systemPrompt());
    agent.setFirstMessage(request.firstMessage());
    agent.setModel(request.model());
    agent.setSttModel(request.sttModel());
    agent.setTtsModel(request.ttsModel());
    agent.setVoiceId(request.voiceId());
    agent.setTools(request.tools());
    agent.setProviderSettings(request.providerSettings());
    return repository.save(agent);
  }

  /** Loads an agent by id and caches it because calling-service fetches agents frequently. */
  @Cacheable(value = "agent-config", key = "#id")
  public AgentConfiguration get(String id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + id));
  }

  /** Moves an agent from draft to active so campaign orchestration can rely on it. */
  @CachePut(value = "agent-config", key = "#id")
  public AgentConfiguration activate(String id) {
    AgentConfiguration agent = get(id);
    agent.setStatus(AgentStatus.ACTIVE);
    return repository.save(agent);
  }
}
