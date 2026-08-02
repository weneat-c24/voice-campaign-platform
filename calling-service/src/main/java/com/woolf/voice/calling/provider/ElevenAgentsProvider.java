package com.woolf.voice.calling.provider;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ElevenAgentsProvider implements AiConversationProvider {
    private final boolean remoteEnabled;
    private final RestClient client;

    public ElevenAgentsProvider(@Value("${ai-providers.remote-enabled}") boolean remoteEnabled,
                                @Value("${ai-providers.elevenlabs-api-key}") String apiKey) {
        this.remoteEnabled = remoteEnabled;
        this.client = RestClient.builder()
                .baseUrl("https://api.elevenlabs.io")
                .defaultHeader("xi-api-key", apiKey)
                .build();
    }

    @Override
    public boolean supports(String provider) { return "ELEVEN_AGENTS".equals(provider); }

    @Override
    public ConversationBootstrap bootstrap(AgentSnapshot agent, String callSessionId) {
        Object externalId = agent.providerSettings() == null ? null
                : agent.providerSettings().get("externalAgentId");
        if (externalId == null) {
            throw new IllegalArgumentException("ELEVEN_AGENTS requires providerSettings.externalAgentId");
        }
        if (!remoteEnabled) {
            return new ConversationBootstrap("ELEVEN_AGENTS", "eleven-local:" + callSessionId);
        }
        Map<?, ?> response = client.get()
                .uri(builder -> builder.path("/v1/convai/conversation/get-signed-url")
                        .queryParam("agent_id", externalId).build())
                .retrieve().body(Map.class);
        Object signedUrl = response == null ? null : response.get("signed_url");
        if (signedUrl == null) throw new IllegalStateException("ElevenLabs did not return a signed URL");
        return new ConversationBootstrap("ELEVEN_AGENTS", signedUrl.toString());
    }
}
