package com.woolf.voice.agent.repository;

import com.woolf.voice.agent.domain.AgentConfiguration;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Provides MongoDB persistence operations for agent configurations through Spring Data. */
public interface AgentRepository extends MongoRepository<AgentConfiguration, String> {
}
