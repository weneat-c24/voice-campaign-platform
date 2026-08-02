package com.woolf.voice.calling.provider;

import java.util.Map;

/** Contains only the agent fields calling-service needs to start an AI conversation. */
public record AgentSnapshot(
    String id,
    String provider,
    String model,
    String sttModel,
    String ttsModel,
    String voiceId,
    Map<String, Object> providerSettings) {}
