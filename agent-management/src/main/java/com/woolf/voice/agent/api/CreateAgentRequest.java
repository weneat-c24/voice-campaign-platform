package com.woolf.voice.agent.api;

import com.woolf.voice.agent.domain.AgentConfiguration;
import com.woolf.voice.agent.domain.AiProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * Carries validated API input for creating an agent, keeping transport fields separate from the
 * persisted domain object.
 */
public record CreateAgentRequest(
    @NotBlank String name,
    String description,
    @NotNull AiProvider provider,
    @NotBlank String systemPrompt,
    @NotBlank String firstMessage,
    @NotBlank String model,
    String sttModel,
    String ttsModel,
    String voiceId,
    List<AgentConfiguration.ToolDefinition> tools,
    Map<String, Object> providerSettings) {}
