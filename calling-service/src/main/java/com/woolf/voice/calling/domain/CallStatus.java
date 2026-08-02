package com.woolf.voice.calling.domain;

/** Normalizes provider-specific call states into statuses used across the platform. */
public enum CallStatus {
  INITIATED,
  RINGING,
  IN_PROGRESS,
  COMPLETED,
  FAILED,
  NO_ANSWER
}
