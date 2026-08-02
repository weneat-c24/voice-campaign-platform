package com.woolf.voice.campaign.domain;

/** Lists campaign lifecycle states that control scheduling and operator visibility. */
public enum CampaignStatus {
  DRAFT,
  ACTIVE,
  PAUSED,
  COMPLETED,
  ARCHIVED
}
