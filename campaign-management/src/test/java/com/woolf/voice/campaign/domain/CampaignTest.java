package com.woolf.voice.campaign.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifies campaign callability rules across lifecycle status and local dialing windows. */
class CampaignTest {
  private Campaign campaign;

  /** Creates an active August 2026 campaign window reused by each callability test. */
  @BeforeEach
  void setUp() {
    campaign = new Campaign();
    campaign.setStatus(CampaignStatus.ACTIVE);
    campaign.setTimezone("Asia/Kolkata");
    campaign.setStartDate(LocalDate.of(2026, 8, 1));
    campaign.setEndDate(LocalDate.of(2026, 8, 31));
    campaign.setDailyStartTime(LocalTime.of(9, 0));
    campaign.setDailyEndTime(LocalTime.of(18, 0));
  }

  /** Ensures the scheduler may dial when the instant falls inside the campaign's local window. */
  @Test
  void acceptsTimeInsideCampaignWindow() {
    assertThat(campaign.isCallableAt(Instant.parse("2026-08-02T06:30:00Z"))).isTrue();
  }

  /** Ensures the scheduler blocks dialing outside the campaign's daily local window. */
  @Test
  void rejectsTimeOutsideDailyWindow() {
    assertThat(campaign.isCallableAt(Instant.parse("2026-08-02T15:30:00Z"))).isFalse();
  }

  /** Ensures paused campaigns are never dialed even when date and time match. */
  @Test
  void rejectsPausedCampaign() {
    campaign.setStatus(CampaignStatus.PAUSED);
    assertThat(campaign.isCallableAt(Instant.parse("2026-08-02T06:30:00Z"))).isFalse();
  }
}
