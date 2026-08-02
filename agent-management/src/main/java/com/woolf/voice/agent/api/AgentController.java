package com.woolf.voice.agent.api;
import com.woolf.voice.agent.domain.AgentConfiguration; import com.woolf.voice.agent.service.AgentService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/agents") public class AgentController {
 private final AgentService service; public AgentController(AgentService service){this.service=service;}
 @PostMapping public ResponseEntity<AgentConfiguration> create(@Valid @RequestBody CreateAgentRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
 @GetMapping("/{id}") public AgentConfiguration get(@PathVariable String id){return service.get(id);}
 @PostMapping("/{id}/activate") public AgentConfiguration activate(@PathVariable String id){return service.activate(id);}
}
