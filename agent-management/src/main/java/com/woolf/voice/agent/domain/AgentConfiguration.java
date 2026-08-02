package com.woolf.voice.agent.domain;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Stores the complete runtime configuration for an AI calling agent so calls can be started from a
 * stable MongoDB snapshot.
 */
@Document("agents")
public class AgentConfiguration {
  @Id private String id;
  private String name;
  private String description;
  private AiProvider provider;
  private AgentStatus status = AgentStatus.DRAFT;
  private String systemPrompt;
  private String firstMessage;
  private String model;
  private String sttModel;
  private String ttsModel;
  private String voiceId;
  private List<ToolDefinition> tools;
  private Map<String, Object> providerSettings;
  @Version private Long version;
  @CreatedDate private Instant createdAt;
  @LastModifiedDate private Instant updatedAt;

  /** Returns the MongoDB identifier used by APIs and cross-service references. */
  public String getId() {
    return id;
  }

  /** Sets the MongoDB identifier during persistence or test setup. */
  public void setId(String id) {
    this.id = id;
  }

  /** Returns the human-readable name operators use to identify the agent. */
  public String getName() {
    return name;
  }

  /** Stores the human-readable name supplied when the agent is created. */
  public void setName(String name) {
    this.name = name;
  }

  /** Returns optional context that explains the agent's business purpose. */
  public String getDescription() {
    return description;
  }

  /** Stores optional context that helps operators distinguish similar agents. */
  public void setDescription(String description) {
    this.description = description;
  }

  /** Returns the AI provider selection used by calling-service routing. */
  public AiProvider getProvider() {
    return provider;
  }

  /** Stores the AI provider selection for later conversation bootstrap. */
  public void setProvider(AiProvider provider) {
    this.provider = provider;
  }

  /** Returns the lifecycle status that controls whether campaigns can use this agent. */
  public AgentStatus getStatus() {
    return status;
  }

  /** Updates the lifecycle status when an agent is activated or retired. */
  public void setStatus(AgentStatus status) {
    this.status = status;
  }

  /** Returns the system prompt that defines the agent's behavior during a call. */
  public String getSystemPrompt() {
    return systemPrompt;
  }

  /** Stores the system prompt so every call starts from the same behavior contract. */
  public void setSystemPrompt(String systemPrompt) {
    this.systemPrompt = systemPrompt;
  }

  /** Returns the first message the agent should say when the conversation starts. */
  public String getFirstMessage() {
    return firstMessage;
  }

  /** Stores the opening message used to keep outbound calls consistent. */
  public void setFirstMessage(String firstMessage) {
    this.firstMessage = firstMessage;
  }

  /** Returns the primary model name sent to the selected AI provider. */
  public String getModel() {
    return model;
  }

  /** Stores the primary model name configured for this agent. */
  public void setModel(String model) {
    this.model = model;
  }

  /** Returns the speech-to-text model used by providers that split voice pipelines. */
  public String getSttModel() {
    return sttModel;
  }

  /** Stores the speech-to-text model for provider-specific audio handling. */
  public void setSttModel(String sttModel) {
    this.sttModel = sttModel;
  }

  /** Returns the text-to-speech model used by providers that synthesize responses. */
  public String getTtsModel() {
    return ttsModel;
  }

  /** Stores the text-to-speech model for provider-specific response audio. */
  public void setTtsModel(String ttsModel) {
    this.ttsModel = ttsModel;
  }

  /** Returns the voice identifier that the audio provider should speak with. */
  public String getVoiceId() {
    return voiceId;
  }

  /** Stores the provider voice identifier selected for the agent. */
  public void setVoiceId(String voiceId) {
    this.voiceId = voiceId;
  }

  /** Returns callable tool definitions exposed to the AI provider. */
  public List<ToolDefinition> getTools() {
    return tools;
  }

  /** Stores callable tool definitions that enable structured actions during calls. */
  public void setTools(List<ToolDefinition> tools) {
    this.tools = tools;
  }

  /** Returns provider-specific settings that do not belong in the common schema. */
  public Map<String, Object> getProviderSettings() {
    return providerSettings;
  }

  /** Stores provider-specific settings such as external agent ids or feature flags. */
  public void setProviderSettings(Map<String, Object> providerSettings) {
    this.providerSettings = providerSettings;
  }

  /** Returns the optimistic-lock version used by MongoDB to protect concurrent edits. */
  public Long getVersion() {
    return version;
  }

  /** Returns when the agent document was first persisted for audit and troubleshooting. */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /** Returns when the agent document was last changed for audit and cache debugging. */
  public Instant getUpdatedAt() {
    return updatedAt;
  }

  /**
   * Describes one structured tool the model can call, including the schema needed by providers that
   * validate tool input.
   */
  public record ToolDefinition(String name, String description, Map<String, Object> inputSchema) {
  }
}
