package com.woolf.voice.campaign.domain;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Stores one callable person or phone number and its retry state within a campaign. */
@Document("leads")
public class Lead {
  @Id private String id;
  private String campaignId;
  private String phoneNumber;
  private String name;
  private Map<String, String> attributes = new HashMap<>();
  private LeadStatus status = LeadStatus.PENDING;
  private int attempts;
  private Instant nextAttemptAt;
  private Instant lastAttemptAt;

  /** Returns the MongoDB identifier used by schedulers and result callbacks. */
  public String getId() {
    return id;
  }

  /** Sets the MongoDB identifier during persistence or test setup. */
  public void setId(String id) {
    this.id = id;
  }

  /** Returns the campaign id that owns this lead. */
  public String getCampaignId() {
    return campaignId;
  }

  /** Stores the owning campaign id so dispatch and analytics can group the lead. */
  public void setCampaignId(String campaignId) {
    this.campaignId = campaignId;
  }

  /** Returns the destination phone number used for outbound dialing. */
  public String getPhoneNumber() {
    return phoneNumber;
  }

  /** Stores the destination phone number imported or submitted for the lead. */
  public void setPhoneNumber(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }

  /** Returns the optional person name used to personalize conversations. */
  public String getName() {
    return name;
  }

  /** Stores the optional person name from API or CSV input. */
  public void setName(String name) {
    this.name = name;
  }

  /** Returns extra lead attributes used for personalization or reporting. */
  public Map<String, String> getAttributes() {
    return attributes;
  }

  /** Stores extra lead attributes while preserving a simple string map for MongoDB and prompts. */
  public void setAttributes(Map<String, String> attributes) {
    this.attributes = attributes;
  }

  /** Returns the current lead state used by retry and analytics workflows. */
  public LeadStatus getStatus() {
    return status;
  }

  /** Updates lead state as it moves through queueing, dialing, and terminal outcomes. */
  public void setStatus(LeadStatus status) {
    this.status = status;
  }

  /** Returns how many dial attempts have already been made for this lead. */
  public int getAttempts() {
    return attempts;
  }

  /** Stores the attempt count used to enforce retry limits and calculate backoff. */
  public void setAttempts(int attempts) {
    this.attempts = attempts;
  }

  /** Returns when the lead is next eligible for scheduling. */
  public Instant getNextAttemptAt() {
    return nextAttemptAt;
  }

  /** Stores when retry scheduling should make this lead eligible again. */
  public void setNextAttemptAt(Instant nextAttemptAt) {
    this.nextAttemptAt = nextAttemptAt;
  }

  /** Returns when the most recent dial attempt started. */
  public Instant getLastAttemptAt() {
    return lastAttemptAt;
  }

  /** Stores the most recent dial attempt time for audit and operational visibility. */
  public void setLastAttemptAt(Instant lastAttemptAt) {
    this.lastAttemptAt = lastAttemptAt;
  }
}
