package com.woolf.voice.campaign.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Verifies retry backoff calculations used after failed or unanswered call attempts. */
class RetryPolicyTest {
  private final RetryPolicy policy = new RetryPolicy(5, 10, 2.0, 60);

  /** Ensures each additional attempt increases delay according to the configured multiplier. */
  @Test
  void increasesDelayExponentially() {
    assertThat(policy.delayForAttempt(1)).isEqualTo(Duration.ofMinutes(10));
    assertThat(policy.delayForAttempt(2)).isEqualTo(Duration.ofMinutes(20));
    assertThat(policy.delayForAttempt(3)).isEqualTo(Duration.ofMinutes(40));
  }

  /** Ensures extreme attempt counts do not exceed the maximum configured delay. */
  @Test
  void capsDelayAtConfiguredMaximum() {
    assertThat(policy.delayForAttempt(10)).isEqualTo(Duration.ofMinutes(60));
  }
}
