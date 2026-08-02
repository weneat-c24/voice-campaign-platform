package com.woolf.voice.calling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the calling-service Spring Boot application that coordinates live outbound calls. */
@SpringBootApplication
public class CallingApplication {

  /** Boots the application so call orchestration, provider routing, and callbacks are available. */
  public static void main(String[] args) {
    SpringApplication.run(CallingApplication.class, args);
  }
}
