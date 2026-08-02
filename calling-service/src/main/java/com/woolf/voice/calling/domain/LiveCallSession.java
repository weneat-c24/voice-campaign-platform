package com.woolf.voice.calling.domain;

import java.time.Instant;

/**
 * Represents one live outbound call and stores enough identifiers to reconcile telephony, AI, and
 * campaign results.
 */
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
    Instant expiresAt) {}
