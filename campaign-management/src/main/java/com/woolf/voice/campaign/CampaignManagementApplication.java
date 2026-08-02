package com.woolf.voice.campaign;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Starts campaign-management and enables scheduled dispatch of due campaign leads. */
@EnableScheduling
@SpringBootApplication
public class CampaignManagementApplication {

  /** Boots the service so campaign APIs, repositories, and schedulers are registered. */
  public static void main(String[] args) {
    SpringApplication.run(CampaignManagementApplication.class, args);
  }
}
