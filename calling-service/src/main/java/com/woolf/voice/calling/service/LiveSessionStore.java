package com.woolf.voice.calling.service;

import com.woolf.voice.calling.domain.LiveCallSession;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

/** Stores active call sessions in Redis so callbacks can be reconciled across service instances. */
@Component
public class LiveSessionStore {
  private final ValueOperations<String, LiveCallSession> values;

  /** Captures Redis value operations once so session reads and writes remain simple. */
  public LiveSessionStore(RedisTemplate<String, LiveCallSession> redis) {
    this.values = redis.opsForValue();
  }

  /** Builds a namespaced Redis key to avoid collisions with other platform data. */
  private String key(String id) {
    return "live-call:" + id;
  }

  /** Saves a session with a TTL matching its expiry so stale calls are cleaned automatically. */
  public void save(LiveCallSession session) {
    values.set(
        key(session.sessionId()), session, Duration.between(Instant.now(), session.expiresAt()));
  }

  /** Reads a session by id and returns Optional.empty when Redis no longer has it. */
  public Optional<LiveCallSession> get(String id) {
    return Optional.ofNullable(values.get(key(id)));
  }
}
