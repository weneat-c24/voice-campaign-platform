package com.woolf.voice.calling.provider;

import org.springframework.stereotype.Component;

@Component
public class OpenAiRealtimeProvider implements AiConversationProvider {
    @Override
    public boolean supports(String provider) { return "OPENAI_REALTIME".equals(provider); }

    @Override
    public ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId) {
        // The media bridge opens the authenticated OpenAI Realtime WebSocket using this model.
        String model = agent.model() == null || agent.model().isBlank() ? "gpt-realtime" : agent.model();
        return new ConversationBootstrap("OPENAI_REALTIME", "realtime:" + model + ":" + callSessionId);
    }
}
