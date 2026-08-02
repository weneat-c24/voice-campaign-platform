package com.woolf.voice.calling.provider;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AiProviderRouter {
    private final List<AiConversationProvider> providers;

    public AiProviderRouter(List<AiConversationProvider> providers) { this.providers = providers; }

    public AiConversationProvider.ConversationBootstrap bootstrap(AgentSnapshot agent, String sessionId) {
        return providers.stream()
                .filter(provider -> provider.supports(agent.provider()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported AI provider: " + agent.provider()))
                .bootstrap(agent, sessionId);
    }
}
