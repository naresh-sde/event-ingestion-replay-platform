package com.naresh.ingestion.dto.response;

import java.time.Instant;

public record IngestEventResponse(
        String eventId,
        String status,
        Instant receivedAt
) {
}
