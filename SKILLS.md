# Java Skills For This Project

## Formatting

- Run `mvn spotless:apply` to format Java and POM files consistently.
- Run `mvn spotless:check` when you only need to verify formatting.
- Keep imports explicit and let Spotless remove unused imports.

## Spring Boot Patterns

- Use `@RestController` only for HTTP request/response mapping.
- Use `@Service` for business workflows and state transitions.
- Use `@Component` for gateways, schedulers, queues, clients, and provider adapters.
- Prefer constructor injection because it keeps classes immutable and easy to unit test.
- Keep request DTOs as records when they are simple transport shapes.

## Persistence Patterns

- Use Spring Data repositories for MongoDB document access.
- Keep domain objects responsible for simple domain decisions, such as `Campaign.isCallableAt`.
- Keep Redis usage isolated in small classes like `RetryQueue` and `LiveSessionStore`.
- Use namespaced Redis keys, for example `campaign:due-leads` and `live-call:{id}`.

## Testing Skills

- Unit test domain rules directly without Spring context when possible.
- Mock repositories for service mapping tests.
- Add focused tests when changing retry, status mapping, CSV parsing, provider routing, or scheduling behavior.
- Start with module-level tests using `mvn -pl <module> test`; run full `mvn test` before handoff when practical.

## Documentation Skills

- Add class Javadocs that explain why the type exists in the platform.
- Add method Javadocs that explain the workflow or decision the method performs.
- Avoid comments that merely repeat the method name; explain the business reason, integration boundary, or operational behavior.
- Keep comments updated when changing behavior so future agents do not preserve stale assumptions.
