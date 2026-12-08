# Event Ingestion & Replay Platform

A production-style, event-driven backend that ingests high-volume events, persists them durably, indexes them for fast search, caches hot reads, and can **replay historical events** back through the pipeline.

Built to demonstrate real distributed-systems patterns: asynchronous processing, durable event storage, search indexing, caching, backpressure recovery via dead-letter queues, and event replay.

## Problem

Ingestion systems must accept bursts of events without dropping data, make events queryable almost immediately, survive downstream failures, and support **reprocessing** of past events (bug fixes, new consumers, backfills). A plain synchronous CRUD service cannot deliver this.

## Architecture

```
                 ┌──────────────┐
   POST /events  │  Ingestion   │  publish (key = eventId)
  ──────────────▶│  Controller  │──────────────┐
                 └──────────────┘              ▼
                                        ┌──────────────┐
                                        │    Kafka      │  topic: events.ingest
                                        │ (backpressure)│  topic: events.dlq
                                        └──────┬───────┘
                                               │ consume
                                               ▼
                                   ┌────────────────────────┐
                                   │  Persistence Service    │
                                   │  (idempotent upsert)    │
                                   └───┬────────┬────────┬───┘
                                       ▼        ▼        ▼
                                  Cassandra  Elastic   Redis
                                 (durable)  (search)  (cache)

  POST /replays ──▶ Replay Service ──▶ read Cassandra (time range) ──▶ republish to Kafka
```

## Tech Stack

- **Java 21**, **Spring Boot 3.3**
- **Apache Kafka** — asynchronous ingestion, backpressure, DLQ
- **Apache Cassandra** — durable, write-optimized event store
- **Elasticsearch** — event search / querying
- **Redis** — hot read cache
- **MapStruct** — DTO/entity mapping
- **Micrometer + Prometheus** — metrics
- **springdoc-openapi** — Swagger UI
- Docker Compose for local infrastructure

## How it works

1. **Ingest** — `POST /api/v1/events` validates the request, builds an `EventEnvelope` (with generated `eventId` and a correlation id), and publishes it to Kafka topic `events.ingest`. The API returns `202 Accepted` immediately.
2. **Persist** — A Kafka consumer reads the envelope and performs an **idempotent upsert** into Cassandra (durable store) and Elasticsearch (search index), then caches the event in Redis with a TTL.
3. **Query** — `GET /api/v1/events/{id}` reads from Redis first, falls back to Cassandra, and re-caches. `GET /api/v1/events?type=&source=` queries Elasticsearch.
4. **Replay** — `POST /api/v1/replays` reads events from Cassandra for a time range and republishes them to Kafka with the `replay` flag set, so the whole pipeline reprocesses them.
5. **Failure handling** — Consumer errors are retried and then routed to `events.dlq` via a `DefaultErrorHandler` + `DeadLetterPublishingRecoverer`.

## Quick Start

```bash
# 1. Start infrastructure (Kafka, Cassandra, Elasticsearch, Redis)
docker compose up -d

# 2. Run the application
./mvnw spring-boot:run
# or: mvn spring-boot:run
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/prometheus

## API

**Ingest an event**

```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -H "X-Correlation-Id: demo-correlation" \
  -d '{
        "eventType": "ORDER_CREATED",
        "source": "order-service",
        "payload": "{\"orderId\":42,\"amount\":199.99}"
      }'
```

Response `202 Accepted`:

```json
{ "eventId": "b1f2...", "status": "RECEIVED", "receivedAt": "2026-01-01T10:00:00Z" }
```

**Get an event**

```bash
curl http://localhost:8080/api/v1/events/{eventId}
```

**Search events**

```bash
curl "http://localhost:8080/api/v1/events?type=ORDER_CREATED"
curl "http://localhost:8080/api/v1/events?source=order-service"
```

**Replay a time range**

```bash
curl -X POST http://localhost:8080/api/v1/replays \
  -H "Content-Type: application/json" \
  -d '{ "from": "2026-01-01T09:00:00Z", "to": "2026-01-01T11:00:00Z", "limit": 500 }'
```

## Design decisions & trade-offs

- **Kafka in front of writes** — decouples ingest latency from persistence and absorbs bursts; trade-off is eventual consistency for reads right after ingest.
- **Idempotent upsert by `eventId`** — makes redelivery and replay safe (at-least-once delivery).
- **Cassandra as source of truth** — write-optimized and horizontally scalable; chosen for append-heavy event data.
- **Elasticsearch for query only** — never the source of truth; it can be rebuilt by replaying Cassandra.
- **Redis cache with TTL** — cuts read latency for hot events; cache misses fall back to Cassandra.
- **Replay bounded by time range + limit** — prevents accidental full-table scans; `ALLOW FILTERING` time queries are acceptable for this POC but would be replaced by a time-bucketed partition key at scale (documented roadmap).

## Performance

Measured locally (single node, Docker on a laptop):

| Path | Throughput / Latency |
|------|----------------------|
| Ingest API (publish to Kafka) | ~ (fill after benchmark) |
| Persist consumer | ~ (fill after benchmark) |
| Get by id (Redis hit) | ~ (fill after benchmark) |

> Benchmarks are produced with `k6`/`hey` against `docker compose` infra and refreshed per release.

## Testing

```bash
mvn test            # unit tests (no infrastructure required)
```

Unit tests cover the MapStruct mappings. Integration tests with Testcontainers (Kafka, Cassandra, Elasticsearch, Redis) are on the roadmap and tagged so the default build stays fast and infra-free.

## Project Structure

```
src/main/java/com/naresh/ingestion
├── config/        # Kafka topics, error handling, OpenAPI
├── controller/    # thin REST controllers
├── dto/           # request/response records
├── mapper/        # MapStruct mappers
├── service/       # interfaces + impl
├── repository/    # Cassandra & Elasticsearch repositories
├── domain/        # events, entities, documents, status
├── messaging/     # Kafka producer & consumer
├── exception/     # exceptions + global handler (ProblemDetail)
├── web/           # correlation-id filter
└── constant/      # topic & path constants
```

## Roadmap

- [ ] Time-bucketed Cassandra partition keys for scalable range replay
- [ ] Testcontainers integration tests
- [ ] Consumer lag + pipeline dashboards (Grafana)
- [ ] OpenTelemetry tracing across ingest → persist → replay
- [ ] Schema registry / event versioning
- [ ] Kubernetes manifests

## License

MIT
