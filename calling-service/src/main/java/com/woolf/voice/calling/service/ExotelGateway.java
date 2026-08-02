package com.woolf.voice.calling.service;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/** Wraps Exotel's call-connect API so orchestration code does not depend on provider request details. */
@Component
public class ExotelGateway {
  private final boolean enabled;
  private final RestClient http;
  private final String sid;
  private final String callback;

  /** Builds an authenticated Exotel client and keeps local mode available for development tests. */
  public ExotelGateway(
      @Value("${exotel.enabled}") boolean enabled,
      @Value("${exotel.base-url}") String url,
      @Value("${exotel.sid}") String sid,
      @Value("${exotel.api-key}") String key,
      @Value("${exotel.api-token}") String token,
      @Value("${exotel.callback-url}") String callback) {
    this.enabled = enabled;
    this.sid = sid;
    this.callback = callback;
    this.http =
        RestClient.builder()
            .baseUrl(url)
            .defaultHeaders(headers -> headers.setBasicAuth(key, token))
            .build();
  }

  /** Starts an outbound provider call or returns a deterministic local id when Exotel is disabled. */
  public String initiate(String from, String to, String sessionId) {
    if (!enabled) {
      return "local-" + sessionId;
    }

    MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
    form.add("From", to);
    form.add("CallerId", from);
    form.add("StatusCallback", callback);
    form.add("StatusCallbackContentType", "json");
    form.add("CustomField", sessionId);

    Map<?, ?> response =
        http.post()
            .uri("/v1/Accounts/{sid}/Calls/connect.json", sid)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(form)
            .retrieve()
            .body(Map.class);
    Object call = response == null ? null : response.get("Call");
    if (call instanceof Map<?, ?> details && details.get("Sid") != null) {
      return details.get("Sid").toString();
    }
    throw new IllegalStateException("Exotel did not return a call SID");
  }
}
