package com.woolf.voice.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class AgentManagementApplication {
    public static void main(String[] args) { SpringApplication.run(AgentManagementApplication.class, args); }
}
