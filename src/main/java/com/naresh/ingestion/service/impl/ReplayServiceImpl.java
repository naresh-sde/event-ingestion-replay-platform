package com.naresh.ingestion.service.impl;

import com.naresh.ingestion.domain.EventEntity;
import com.naresh.ingestion.domain.EventEnvelope;
import com.naresh.ingestion.dto.request.ReplayRequest;
import com.naresh.ingestion.dto.response.ReplayResponse;
import com.naresh.ingestion.mapper.EventMapper;
import com.naresh.ingestion.messaging.EventProducer;
import com.naresh.ingestion.repository.EventCassandraRepository;
import com.naresh.ingestion.service.ReplayService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReplayServiceImpl implements ReplayService {

    private static final int DEFAULT_LIMIT = 1000;
    private static final int MAX_LIMIT = 10_000;

    private final EventCassandraRepository cassandraRepository;
    private final EventProducer producer;
    private final EventMapper mapper;

    public ReplayServiceImpl(EventCassandraRepository cassandraRepository,
                             EventProducer producer,
                             EventMapper mapper) {
        this.cassandraRepository = cassandraRepository;
        this.producer = producer;
        this.mapper = mapper;
    }

    @Override
    public ReplayResponse replay(ReplayRequest request) {
        Instant to = request.to() != null ? request.to() : Instant.now();
        Instant from = request.from() != null ? request.from() : to.minus(1, ChronoUnit.HOURS);
        int limit = resolveLimit(request.limit());

        List<EventEntity> events = cassandraRepository.findByOccurredAtBetween(from, to);
        List<EventEnvelope> replayable = events.stream()
                .limit(limit)
                .map(this::toReplayEnvelope)
                .toList();

        replayable.forEach(producer::publish);

        return new ReplayResponse(replayable.size(), from, to, Instant.now());
    }

    private EventEnvelope toReplayEnvelope(EventEntity entity) {
        EventEnvelope envelope = mapper.toEnvelope(entity);
        return new EventEnvelope(
                envelope.eventId(),
                envelope.eventType(),
                envelope.source(),
                envelope.payload(),
                envelope.occurredAt(),
                envelope.correlationId(),
                true);
    }

    private int resolveLimit(Integer requested) {
        if (requested == null || requested <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(requested, MAX_LIMIT);
    }
}
