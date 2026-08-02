package com.woolf.voice.calling.provider;

import java.util.Map;

public record AgentSnapshot(
        String id,
        String provider,
        String model,
        String sttModel,
        String ttsModel,
        String voiceId,
        Map<String, Object> providerSettings) {
}
