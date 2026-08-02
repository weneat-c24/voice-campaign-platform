package com.woolf.voice.campaign.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Stores campaign configuration and dialing windows so schedulers know when leads may be called. */
@Document("campaigns")
public class Campaign {
  @Id private String id;
  private String name;
  private String agentId;
  private String callerPhoneNumber;
  private CampaignStatus status = CampaignStatus.DRAFT;
  private LocalDate startDate;
  private LocalDate endDate;
  private LocalTime dailyStartTime;
  private LocalTime dailyEndTime;
  private String timezone = "Asia/Kolkata";
  private RetryPolicy retryPolicy;

  /** Returns the MongoDB identifier used by APIs, leads, and dispatch requests. */
  public String getId() {
    return id;
  }

  /** Sets the MongoDB identifier during persistence or test setup. */
  public void setId(String id) {
    this.id = id;
  }

  /** Returns the operator-facing campaign name. */
  public String getName() {
    return name;
  }

  /** Stores the operator-facing campaign name supplied by the API. */
  public void setName(String name) {
    this.name = name;
  }

  /** Returns the agent id that should handle all leads in this campaign. */
  public String getAgentId() {
    return agentId;
  }

  /** Stores the agent id so dispatch can connect leads to the correct AI agent. */
  public void setAgentId(String agentId) {
    this.agentId = agentId;
  }

  /** Returns the caller id phone number used by the telephony provider. */
  public String getCallerPhoneNumber() {
    return callerPhoneNumber;
  }

  /** Stores the caller id phone number for outbound dialing. */
  public void setCallerPhoneNumber(String callerPhoneNumber) {
    this.callerPhoneNumber = callerPhoneNumber;
  }

  /** Returns the lifecycle status that controls whether the scheduler may dial. */
  public CampaignStatus getStatus() {
    return status;
  }

  /** Updates lifecycle status when operators activate, pause, or retire campaigns. */
  public void setStatus(CampaignStatus status) {
    this.status = status;
  }

  /** Returns the first date on which campaign calls are allowed. */
  public LocalDate getStartDate() {
    return startDate;
  }

  /** Stores the first date on which campaign calls are allowed. */
  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }

  /** Returns the final date on which campaign calls are allowed. */
  public LocalDate getEndDate() {
    return endDate;
  }

  /** Stores the final date on which campaign calls are allowed. */
  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }

  /** Returns the daily local start time for dialing. */
  public LocalTime getDailyStartTime() {
    return dailyStartTime;
  }

  /** Stores the daily local start time so dialing respects business hours. */
  public void setDailyStartTime(LocalTime dailyStartTime) {
    this.dailyStartTime = dailyStartTime;
  }

  /** Returns the daily local end time for dialing. */
  public LocalTime getDailyEndTime() {
    return dailyEndTime;
  }

  /** Stores the daily local end time so dialing stops at the configured cutoff. */
  public void setDailyEndTime(LocalTime dailyEndTime) {
    this.dailyEndTime = dailyEndTime;
  }

  /** Returns the timezone used to interpret local campaign dates and times. */
  public String getTimezone() {
    return timezone;
  }

  /** Stores the timezone so global schedulers evaluate the campaign window correctly. */
  public void setTimezone(String timezone) {
    this.timezone = timezone;
  }

  /** Returns the retry policy used when leads fail or do not answer. */
  public RetryPolicy getRetryPolicy() {
    return retryPolicy;
  }

  /** Stores retry behavior so lead result handling can schedule future attempts. */
  public void setRetryPolicy(RetryPolicy retryPolicy) {
    this.retryPolicy = retryPolicy;
  }

  /** Checks campaign status, date range, local time range, and timezone before any lead is dialed. */
  public boolean isCallableAt(Instant instant) {
    ZonedDateTime now = instant.atZone(ZoneId.of(timezone));
    return status == CampaignStatus.ACTIVE
        && !now.toLocalDate().isBefore(startDate)
        && !now.toLocalDate().isAfter(endDate)
        && !now.toLocalTime().isBefore(dailyStartTime)
        && !now.toLocalTime().isAfter(dailyEndTime);
  }
}
