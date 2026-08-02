package com.woolf.voice.campaign.service;

import java.time.Instant;
import java.util.Set;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** Maintains a Redis sorted set of leads keyed by the time they become eligible for dialing. */
@Component
public class RetryQueue {
  private static final String KEY = "campaign:due-leads";

  private final StringRedisTemplate redis;

  /** Uses Redis sorted-set operations so due leads can be fetched by timestamp score. */
  public RetryQueue(StringRedisTemplate redis) {
    this.redis = redis;
  }

  /** Adds or updates a lead's due timestamp in the queue. */
  public void schedule(String leadId, Instant dueAt) {
    redis.opsForZSet().add(KEY, leadId, dueAt.toEpochMilli());
  }

  /** Returns due lead ids and removes them to avoid duplicate dispatch by future scheduler ticks. */
  public Set<String> popDue(Instant now, int limit) {
    Set<String> ids = redis.opsForZSet().rangeByScore(KEY, 0, now.toEpochMilli(), 0, limit);
    if (ids != null) {
      ids.forEach(id -> redis.opsForZSet().remove(KEY, id));
    }
    return ids == null ? Set.of() : ids;
  }
}
