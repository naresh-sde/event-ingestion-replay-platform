package com.naresh.ingestion.dto.response;

import java.time.Instant;

public record EventResponse(
        String eventId,
        String eventType,
        String source,
        String payload,
        String status,
        Instant occurredAt,
        Instant receivedAt,
        String correlationId
) {
}
