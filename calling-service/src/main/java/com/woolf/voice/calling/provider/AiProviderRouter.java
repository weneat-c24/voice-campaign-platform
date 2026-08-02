package com.woolf.voice.calling.provider;

import java.util.List;
import org.springframework.stereotype.Component;

/** Selects the concrete AI provider implementation for each agent configuration. */
@Component
public class AiProviderRouter {
  private final List<AiConversationProvider> providers;

  /** Receives all provider implementations so routing can use Spring's component discovery. */
  public AiProviderRouter(List<AiConversationProvider> providers) {
    this.providers = providers;
  }

  /** Finds a provider that supports the agent and delegates conversation bootstrap to it. */
  public AiConversationProvider.ConversationBootstrap bootstrap(AgentSnapshot agent, String sessionId) {
    return providers.stream()
        .filter(provider -> provider.supports(agent.provider()))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unsupported AI provider: " + agent.provider()))
        .bootstrap(agent, sessionId);
  }
}
