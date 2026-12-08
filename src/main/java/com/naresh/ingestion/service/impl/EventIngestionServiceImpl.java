package com.naresh.ingestion.service.impl;

import com.naresh.ingestion.domain.EventEnvelope;
import com.naresh.ingestion.domain.EventStatus;
import com.naresh.ingestion.dto.request.IngestEventRequest;
import com.naresh.ingestion.dto.response.IngestEventResponse;
import com.naresh.ingestion.messaging.EventProducer;
import com.naresh.ingestion.service.EventIngestionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class EventIngestionServiceImpl implements EventIngestionService {

    private final EventProducer producer;
    private final Counter ingestedCounter;

    public EventIngestionServiceImpl(EventProducer producer, MeterRegistry meterRegistry) {
        this.producer = producer;
        this.ingestedCounter = Counter.builder("events.ingested")
                .description("Total events accepted for ingestion")
                .register(meterRegistry);
    }

    @Override
    public IngestEventResponse ingest(IngestEventRequest request, String correlationId) {
        Instant occurredAt = request.occurredAt() != null ? request.occurredAt() : Instant.now();
        EventEnvelope envelope = new EventEnvelope(
                UUID.randomUUID().toString(),
                request.eventType(),
                request.source(),
                request.payload(),
                occurredAt,
                correlationId,
                false);

        producer.publish(envelope);
        ingestedCounter.increment();

        return new IngestEventResponse(envelope.eventId(), EventStatus.RECEIVED, Instant.now());
    }
}
