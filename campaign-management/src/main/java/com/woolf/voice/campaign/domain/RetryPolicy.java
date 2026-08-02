package com.woolf.voice.campaign.domain;

import java.time.Duration;

/** Defines how failed or unanswered leads should be delayed before the next dial attempt. */
public record RetryPolicy(
    int maxAttempts, int initialDelayMinutes, double multiplier, int maxDelayMinutes) {

  /** Calculates exponential backoff for a completed attempt while enforcing the configured cap. */
  public Duration delayForAttempt(int attemptsCompleted) {
    long delay =
        Math.round(initialDelayMinutes * Math.pow(multiplier, Math.max(0, attemptsCompleted - 1)));
    return Duration.ofMinutes(Math.min(delay, maxDelayMinutes));
  }
}
