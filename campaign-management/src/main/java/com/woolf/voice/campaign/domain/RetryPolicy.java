package com.woolf.voice.campaign.domain;
import java.time.Duration;
public record RetryPolicy(int maxAttempts, int initialDelayMinutes, double multiplier, int maxDelayMinutes) {
 public Duration delayForAttempt(int attemptsCompleted) { long delay=Math.round(initialDelayMinutes*Math.pow(multiplier, Math.max(0, attemptsCompleted-1))); return Duration.ofMinutes(Math.min(delay,maxDelayMinutes)); }
}
