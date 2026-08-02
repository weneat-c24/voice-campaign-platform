package com.woolf.voice.agent.domain;

/** Identifies the AI runtime strategy that the calling service should use for an agent. */
public enum AiProvider {
  OPENAI_REALTIME,
  ELEVEN_AGENTS,
  OPENAI_CHAT_COMPLETION
}
