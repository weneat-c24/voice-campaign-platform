package com.woolf.voice.campaign.domain;

/** Lists lead lifecycle states used by retry, dialing, and campaign analytics workflows. */
public enum LeadStatus {
  PENDING,
  QUEUED,
  DIALING,
  ANSWERED,
  NO_ANSWER,
  FAILED,
  EXHAUSTED,
  DO_NOT_CALL
}
