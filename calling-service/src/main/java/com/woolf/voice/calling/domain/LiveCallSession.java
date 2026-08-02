package com.woolf.voice.calling.domain;

import java.time.Instant;

public record LiveCallSession(
        String sessionId,
        String providerCallId,
        String campaignId,
        String leadId,
        String agentId,
        String fromPhoneNumber,
        String toPhoneNumber,
        String aiProvider,
        String aiSessionReference,
        CallStatus status,
        Instant startedAt,
        Instant expiresAt) {
}
