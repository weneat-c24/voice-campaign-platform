package com.woolf.voice.agent.domain;

import java.util.List;
import java.util.Map;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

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
    @CreatedDate private java.time.Instant createdAt;
    @LastModifiedDate private java.time.Instant updatedAt;
    public String getId() { return id; } public void setId(String v) { id=v; }
    public String getName() { return name; } public void setName(String v) { name=v; }
    public String getDescription() { return description; } public void setDescription(String v) { description=v; }
    public AiProvider getProvider() { return provider; } public void setProvider(AiProvider v) { provider=v; }
    public AgentStatus getStatus() { return status; } public void setStatus(AgentStatus v) { status=v; }
    public String getSystemPrompt() { return systemPrompt; } public void setSystemPrompt(String v) { systemPrompt=v; }
    public String getFirstMessage() { return firstMessage; } public void setFirstMessage(String v) { firstMessage=v; }
    public String getModel() { return model; } public void setModel(String v) { model=v; }
    public String getSttModel() { return sttModel; } public void setSttModel(String v) { sttModel=v; }
    public String getTtsModel() { return ttsModel; } public void setTtsModel(String v) { ttsModel=v; }
    public String getVoiceId() { return voiceId; } public void setVoiceId(String v) { voiceId=v; }
    public List<ToolDefinition> getTools() { return tools; } public void setTools(List<ToolDefinition> v) { tools=v; }
    public Map<String,Object> getProviderSettings() { return providerSettings; } public void setProviderSettings(Map<String,Object> v) { providerSettings=v; }
    public Long getVersion() { return version; } public java.time.Instant getCreatedAt() { return createdAt; } public java.time.Instant getUpdatedAt() { return updatedAt; }
    public record ToolDefinition(String name, String description, Map<String, Object> inputSchema) {}
}
