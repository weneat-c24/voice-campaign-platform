# Voice Campaign Platform

A modular Spring Boot platform for designing AI voice agents, running inbound/outbound lead campaigns, and managing live phone-call sessions.

## Services

| Service | Port | Persistence | Responsibility |
| --- | ---: | --- | --- |
| `agent-management` | 8081 | MongoDB + Redis | Versioned AI-agent definitions, prompt/tool/model configuration, and a cached read model. |
| `campaign-management` | 8082 | MongoDB + Redis | Campaign windows, CSV lead intake, retry scheduling, and campaign analytics. |
| `calling-service` | 8083 | Redis | Short-lived live-call sessions, Exotel call initiation, and provider status callbacks. |

## Architecture

```text
Admin -> Agent Management -> MongoDB / Redis cache
Admin -> Campaign Management -> MongoDB / Redis retry queue -> Calling Service -> Exotel
                                                         <- Exotel status callbacks
Calling Service -> Redis live session state -> OpenAI / ElevenLabs provider adapters
```

MongoDB keeps durable business records. Redis holds fast-expiring cache entries, retry schedules, and only the active call-session state. API secrets are never committed: copy `.env.example` to `.env` for local development.

## Run locally

Prerequisites: Java 21+, Maven 3.9+, and Docker.

```bash
docker compose up -d
mvn clean test
mvn -pl agent-management spring-boot:run
```

Start the other services in separate terminals by replacing the Maven module name. The project defaults to `mongodb://localhost:27017/voice_platform` and `redis://localhost:6379`.

## Core workflows

1. Create an agent using `POST /api/v1/agents` and choose `OPENAI_REALTIME`, `ELEVEN_AGENTS`, or `OPENAI_CHAT_COMPLETION`.
2. Create a campaign using `POST /api/v1/campaigns`, supplying the selected agent ID, caller number, call window, and retry policy.
3. Upload one lead using `POST /api/v1/campaigns/{id}/leads`, or import a CSV file at `POST /api/v1/campaigns/{id}/leads/import` using multipart field `file`. CSV requires a `phone_number` header and accepts `name` plus arbitrary attribute columns.
4. The scheduler queues due leads, initiates calls, records provider callbacks, and exposes analytics at `GET /api/v1/campaigns/{id}/analytics`.

## Third-party integration notes

`calling-service` has an Exotel HTTP adapter designed to be configured with environment variables. The call orchestrator loads the selected agent and routes it through an OpenAI Realtime, ElevenLabs Agents, or OpenAI chat-completion pipeline adapter. ElevenLabs signed URLs are requested server-side so its API key is not exposed. Remote telephony and AI execution are disabled by default to prevent accidental paid calls.

## Tests

The repository currently contains nine deterministic unit tests covering agent request mapping, campaign time-window rules, bounded exponential retries, quoted CSV parsing, and AI-provider routing.

```bash
mvn test
```

The project report is available in both editable Word and final PDF form under `docs/`. Replace the bracketed student name, Scaler email, module dates, and signature fields before final submission.

## Repository hygiene

Use conventional commits as milestones, for example: `chore: bootstrap multi-module services`, `feat: add agent configuration API`, `feat: add retry scheduler`, and `docs: add project report`. Keep `.env` untracked and publish only after credentials are verified absent from history.
