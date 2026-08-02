package com.woolf.voice.calling.provider;

import org.springframework.stereotype.Component;

/** Represents the split STT/OpenAI-chat/TTS pipeline for agents not using realtime audio. */
@Component
public class OpenAiChatCompletionProvider implements AiConversationProvider {

  /** Ensures this implementation handles only OPENAI_CHAT_COMPLETION agents. */
  @Override
  public boolean supports(String provider) {
    return "OPENAI_CHAT_COMPLETION".equals(provider);
  }

  /** Creates a pipeline reference that the media bridge can use to route staged audio processing. */
  @Override
  public ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId) {
    return new ConversationBootstrap("OPENAI_CHAT_COMPLETION", "pipeline:" + callSessionId);
  }
}
