package com.woolf.voice.agent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.woolf.voice.agent.api.CreateAgentRequest;
import com.woolf.voice.agent.domain.AgentConfiguration;
import com.woolf.voice.agent.domain.AiProvider;
import com.woolf.voice.agent.repository.AgentRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Verifies that agent service behavior is correct without requiring MongoDB. */
@ExtendWith(MockitoExtension.class)
class AgentServiceTest {
  @Mock AgentRepository repository;

  /** Ensures create requests are copied into the persisted domain model. */
  @Test
  void mapsCreateRequestToPersistentConfiguration() {
    when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    AgentService service = new AgentService(repository);
    CreateAgentRequest request =
        new CreateAgentRequest(
            "Collections assistant",
            "Calls overdue customers",
            AiProvider.OPENAI_REALTIME,
            "Be helpful",
            "Hello",
            "gpt-realtime",
            null,
            null,
            "voice-1",
            List.of(),
            Map.of());

    AgentConfiguration created = service.create(request);

    assertThat(created.getName()).isEqualTo("Collections assistant");
    assertThat(created.getProvider()).isEqualTo(AiProvider.OPENAI_REALTIME);
    assertThat(created.getSystemPrompt()).isEqualTo("Be helpful");
  }
}
