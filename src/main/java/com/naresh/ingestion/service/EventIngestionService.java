package com.naresh.ingestion.service;

import com.naresh.ingestion.dto.request.IngestEventRequest;
import com.naresh.ingestion.dto.response.IngestEventResponse;

public interface EventIngestionService {

    IngestEventResponse ingest(IngestEventRequest request, String correlationId);
}
