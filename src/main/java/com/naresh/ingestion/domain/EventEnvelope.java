package com.naresh.ingestion.domain;

import java.time.Instant;

public record EventEnvelope(
        String eventId,
        String eventType,
        String source,
        String payload,
        Instant occurredAt,
        String correlationId,
        boolean replay
) {
}
