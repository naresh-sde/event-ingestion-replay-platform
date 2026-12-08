package com.naresh.ingestion.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record IngestEventRequest(
        @NotBlank String eventType,
        @NotBlank String source,
        String payload,
        Instant occurredAt
) {
}
