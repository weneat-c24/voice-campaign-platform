package com.woolf.voice.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/** Starts the agent-management Spring Boot service and enables cached agent lookups. */
@EnableCaching
@SpringBootApplication
public class AgentManagementApplication {

  /** Boots the service so Spring can expose agent configuration APIs and repositories. */
  public static void main(String[] args) {
    SpringApplication.run(AgentManagementApplication.class, args);
  }
}
