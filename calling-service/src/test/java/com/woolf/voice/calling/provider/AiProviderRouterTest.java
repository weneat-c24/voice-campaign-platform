package com.woolf.voice.calling.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AiProviderRouterTest {
    private final AiProviderRouter router = new AiProviderRouter(
            List.of(new OpenAiRealtimeProvider(), new OpenAiChatCompletionProvider()));

    @Test
    void routesRealtimeAgentToRealtimeProvider() {
        AgentSnapshot agent = new AgentSnapshot("a1", "OPENAI_REALTIME", "gpt-realtime",
                null, null, null, Map.of());
        assertThat(router.bootstrap(agent, "session-1").provider()).isEqualTo("OPENAI_REALTIME");
    }

    @Test
    void rejectsUnknownProvider() {
        AgentSnapshot agent = new AgentSnapshot("a1", "UNKNOWN", "model", null, null, null, Map.of());
        assertThatThrownBy(() -> router.bootstrap(agent, "session-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported AI provider");
    }
}
