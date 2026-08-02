package com.woolf.voice.campaign.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class RetryPolicyTest {
    private final RetryPolicy policy = new RetryPolicy(5, 10, 2.0, 60);

    @Test
    void increasesDelayExponentially() {
        assertThat(policy.delayForAttempt(1)).isEqualTo(Duration.ofMinutes(10));
        assertThat(policy.delayForAttempt(2)).isEqualTo(Duration.ofMinutes(20));
        assertThat(policy.delayForAttempt(3)).isEqualTo(Duration.ofMinutes(40));
    }

    @Test
    void capsDelayAtConfiguredMaximum() {
        assertThat(policy.delayForAttempt(10)).isEqualTo(Duration.ofMinutes(60));
    }
}
