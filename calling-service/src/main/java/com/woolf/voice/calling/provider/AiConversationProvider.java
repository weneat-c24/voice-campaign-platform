package com.woolf.voice.calling.provider;

/** Defines the contract every AI backend implements so call orchestration can stay provider-neutral. */
public interface AiConversationProvider {

  /** Reports whether this implementation can handle the configured provider name. */
  boolean supports(String provider);

  /** Initializes provider-specific conversation state for a call session. */
  ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId);

  /** Returns the provider label and session reference needed by the telephony media bridge. */
  record ConversationBootstrap(String provider, String sessionReference) {}
}
