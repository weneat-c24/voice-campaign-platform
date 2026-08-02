package com.woolf.voice.campaign.api;

import com.woolf.voice.campaign.domain.RetryPolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/** Groups campaign API request records to keep controller method signatures compact. */
public final class Requests {

  /** Prevents instantiation because this type is only a namespace for request DTO records. */
  private Requests() {}

  /** Carries validated campaign setup fields before they are mapped to the domain object. */
  public record CreateCampaign(
      @NotBlank String name,
      @NotBlank String agentId,
      @NotBlank String callerPhoneNumber,
      @NotNull LocalDate startDate,
      @NotNull LocalDate endDate,
      @NotNull LocalTime dailyStartTime,
      @NotNull LocalTime dailyEndTime,
      @NotBlank String timezone,
      @NotNull RetryPolicy retryPolicy) {}

  /** Carries one lead submission with optional personalization attributes. */
  public record AddLead(
      @NotBlank String phoneNumber, String name, Map<String, String> attributes) {}
}
