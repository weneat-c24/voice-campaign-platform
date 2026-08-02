# Agent Instructions

## Project Shape

- This is a Java 21, Spring Boot 3.4.x, Maven multi-module project.
- Modules:
  - `agent-management`: Stores and serves AI agent configuration from MongoDB.
  - `campaign-management`: Owns campaigns, leads, retry scheduling, CSV import, and analytics.
  - `calling-service`: Starts outbound calls, routes AI providers, stores live sessions in Redis, and receives telephony callbacks.
- Shared infrastructure is expected through MongoDB and Redis; local integration behavior is controlled by each module's `application.yml`.

## Build And Validation

- Use `mvn spotless:apply` before finalizing formatting-only or broad Java edits.
- Use `mvn test` after code changes that affect behavior.
- Use targeted module tests while iterating, for example `mvn -pl campaign-management test`.
- Do not commit generated files from `target/`, IDE metadata, logs, or local environment files.

## Code Style

- Keep Java formatted with Spotless using Google Java Format.
- Prefer constructor injection for Spring components.
- Keep controllers thin; put business rules in services.
- Keep provider-specific HTTP details behind gateway/client/provider classes.
- Use clear names instead of abbreviations; avoid one-letter variables outside small stream lambdas.
- Add Javadoc comments for classes and non-trivial methods explaining purpose, behavior, and why the type exists.

## Architecture Rules

- `campaign-management` can call `calling-service`; it should not know telephony provider request details.
- `calling-service` can call `agent-management`; it should only depend on the agent snapshot fields needed to bootstrap calls.
- Retry scheduling belongs in `campaign-management`; live call session state belongs in `calling-service`.
- Keep Redis keys namespaced and stable because schedulers and callback handlers depend on them.
- Keep MongoDB document names stable unless a migration plan is included.

## Safety Notes

- Do not hard-code production API keys, tokens, phone numbers, or provider credentials.
- Preserve local-disable flags such as `calling-service.enabled`, `campaign-service.enabled`, `exotel.enabled`, and `ai-providers.remote-enabled`.
- Treat outbound dialing and provider callback changes as high-impact; validate status mapping and retry behavior with tests.
