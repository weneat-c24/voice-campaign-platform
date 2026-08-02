package com.woolf.voice.calling.provider;

import org.springframework.stereotype.Component;

/** Bootstraps OpenAI Realtime sessions for agents that run direct low-latency voice calls. */
@Component
public class OpenAiRealtimeProvider implements AiConversationProvider {

  /** Ensures this implementation handles only OPENAI_REALTIME agents. */
  @Override
  public boolean supports(String provider) {
    return "OPENAI_REALTIME".equals(provider);
  }

  /** Builds a realtime session reference with a safe default model when none is configured. */
  @Override
  public ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId) {
    String model = agent.model() == null || agent.model().isBlank() ? "gpt-realtime" : agent.model();
    return new ConversationBootstrap("OPENAI_REALTIME", "realtime:" + model + ":" + callSessionId);
  }
}
