package com.woolf.voice.campaign.api;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converts common API exceptions into consistent JSON error responses. */
@RestControllerAdvice
public class ApiExceptionHandler {

  /** Maps business validation failures to HTTP 400 responses with a clear message. */
  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  Map<String, Object> badRequest(IllegalArgumentException exception) {
    return error(exception.getMessage());
  }

  /** Extracts the first bean-validation error so clients can fix malformed requests quickly. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  Map<String, Object> validation(MethodArgumentNotValidException exception) {
    String message =
        exception.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .orElse("Request validation failed");
    return error(message);
  }

  /** Builds the shared error body shape used by API exception handlers. */
  private Map<String, Object> error(String message) {
    return Map.of("timestamp", Instant.now(), "status", 400, "message", message);
  }
}
