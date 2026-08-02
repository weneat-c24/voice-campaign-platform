package com.woolf.voice.agent.service;
import com.woolf.voice.agent.api.CreateAgentRequest; import com.woolf.voice.agent.domain.*; import com.woolf.voice.agent.repository.AgentRepository;
import org.springframework.cache.annotation.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;

@Service public class AgentService {
  private final AgentRepository repository; public AgentService(AgentRepository repository) { this.repository=repository; }
  @CachePut(value="agent-config", key="#result.id") @Transactional public AgentConfiguration create(CreateAgentRequest r) {
    AgentConfiguration a=new AgentConfiguration(); a.setName(r.name()); a.setDescription(r.description()); a.setProvider(r.provider()); a.setSystemPrompt(r.systemPrompt()); a.setFirstMessage(r.firstMessage()); a.setModel(r.model()); a.setSttModel(r.sttModel()); a.setTtsModel(r.ttsModel()); a.setVoiceId(r.voiceId()); a.setTools(r.tools()); a.setProviderSettings(r.providerSettings()); return repository.save(a);
  }
  @Cacheable(value="agent-config", key="#id") public AgentConfiguration get(String id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Agent not found: "+id)); }
  @CachePut(value="agent-config", key="#id") public AgentConfiguration activate(String id) { AgentConfiguration a=get(id); a.setStatus(AgentStatus.ACTIVE); return repository.save(a); }
}
