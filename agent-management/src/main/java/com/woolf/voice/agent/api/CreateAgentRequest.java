package com.woolf.voice.agent.api;
import com.woolf.voice.agent.domain.*; import jakarta.validation.constraints.*; import java.util.*;
public record CreateAgentRequest(@NotBlank String name, String description, @NotNull AiProvider provider, @NotBlank String systemPrompt, @NotBlank String firstMessage, @NotBlank String model, String sttModel, String ttsModel, String voiceId, List<AgentConfiguration.ToolDefinition> tools, Map<String,Object> providerSettings) {}
