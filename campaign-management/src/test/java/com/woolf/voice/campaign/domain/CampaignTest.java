package com.woolf.voice.campaign.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CampaignTest {
    private Campaign campaign;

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

    @Test
    void acceptsTimeInsideCampaignWindow() {
        assertThat(campaign.isCallableAt(Instant.parse("2026-08-02T06:30:00Z"))).isTrue();
    }

    @Test
    void rejectsTimeOutsideDailyWindow() {
        assertThat(campaign.isCallableAt(Instant.parse("2026-08-02T15:30:00Z"))).isFalse();
    }

    @Test
    void rejectsPausedCampaign() {
        campaign.setStatus(CampaignStatus.PAUSED);
        assertThat(campaign.isCallableAt(Instant.parse("2026-08-02T06:30:00Z"))).isFalse();
    }
}
