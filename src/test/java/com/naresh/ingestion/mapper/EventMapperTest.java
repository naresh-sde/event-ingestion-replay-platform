package com.naresh.ingestion.mapper;

import com.naresh.ingestion.domain.EventDocument;
import com.naresh.ingestion.domain.EventEntity;
import com.naresh.ingestion.domain.EventEnvelope;
import com.naresh.ingestion.dto.response.EventResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class EventMapperTest {

    private final EventMapper mapper = Mappers.getMapper(EventMapper.class);

    private final EventEnvelope envelope = new EventEnvelope(
            "evt-1",
            "ORDER_CREATED",
            "order-service",
            "{\"orderId\":42}",
            Instant.parse("2026-01-01T10:00:00Z"),
            "corr-1",
            false);

    @Test
    void mapsEnvelopeToEntity() {
        EventEntity entity = mapper.toEntity(envelope);

        assertThat(entity.getEventId()).isEqualTo("evt-1");
        assertThat(entity.getEventType()).isEqualTo("ORDER_CREATED");
        assertThat(entity.getOccurredAt()).isEqualTo(Instant.parse("2026-01-01T10:00:00Z"));
        assertThat(entity.getCorrelationId()).isEqualTo("corr-1");
    }

    @Test
    void mapsEnvelopeToDocument() {
        EventDocument document = mapper.toDocument(envelope);

        assertThat(document.getEventId()).isEqualTo("evt-1");
        assertThat(document.getSource()).isEqualTo("order-service");
    }

    @Test
    void mapsEntityToEnvelope() {
        EventEnvelope result = mapper.toEnvelope(mapper.toEntity(envelope));

        assertThat(result.eventId()).isEqualTo("evt-1");
        assertThat(result.eventType()).isEqualTo("ORDER_CREATED");
    }

    @Test
    void mapsEntityToResponse() {
        EventEntity entity = mapper.toEntity(envelope);
        entity.setStatus("PERSISTED");
        entity.setReceivedAt(Instant.parse("2026-01-01T10:00:05Z"));

        EventResponse response = mapper.toResponse(entity);

        assertThat(response.eventId()).isEqualTo("evt-1");
        assertThat(response.status()).isEqualTo("PERSISTED");
    }
}
