package com.naresh.ingestion.dto.request;

import java.time.Instant;

public record ReplayRequest(
        Instant from,
        Instant to,
        Integer limit
) {
}
