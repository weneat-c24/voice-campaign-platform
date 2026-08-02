package com.woolf.voice.calling.provider;

import org.springframework.stereotype.Component;

@Component
public class OpenAiChatCompletionProvider implements AiConversationProvider {
    @Override
    public boolean supports(String provider) { return "OPENAI_CHAT_COMPLETION".equals(provider); }

    @Override
    public ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId) {
        // This mode routes audio through ElevenLabs STT/TTS with OpenAI chat between the two stages.
        return new ConversationBootstrap("OPENAI_CHAT_COMPLETION", "pipeline:" + callSessionId);
    }
}
