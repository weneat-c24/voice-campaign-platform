package com.woolf.voice.calling.provider;

public interface AiConversationProvider {
    boolean supports(String provider);
    ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId);

    record ConversationBootstrap(String provider, String sessionReference) {}
}
