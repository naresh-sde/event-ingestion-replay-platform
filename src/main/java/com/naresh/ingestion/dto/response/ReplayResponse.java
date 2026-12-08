package com.naresh.ingestion.dto.response;

import java.time.Instant;

public record ReplayResponse(
        int replayedCount,
        Instant from,
        Instant to,
        Instant triggeredAt
) {
}
