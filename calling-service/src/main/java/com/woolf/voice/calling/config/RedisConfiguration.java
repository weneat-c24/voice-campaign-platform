package com.woolf.voice.calling.config;

import com.woolf.voice.calling.domain.LiveCallSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/** Configures Redis serialization for live call sessions stored outside the JVM. */
@Configuration
public class RedisConfiguration {

  /** Creates the Redis template used to write session records with String keys and JSON values. */
  @Bean
  RedisTemplate<String, LiveCallSession> liveCallRedisTemplate(RedisConnectionFactory factory) {
    RedisTemplate<String, LiveCallSession> template = new RedisTemplate<>();
    template.setConnectionFactory(factory);
    template.setKeySerializer(new StringRedisSerializer());
    template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
    return template;
  }
}
