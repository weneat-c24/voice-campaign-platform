package com.woolf.voice.agent.repository;
import com.woolf.voice.agent.domain.AgentConfiguration; import org.springframework.data.mongodb.repository.MongoRepository;
public interface AgentRepository extends MongoRepository<AgentConfiguration, String> {}
