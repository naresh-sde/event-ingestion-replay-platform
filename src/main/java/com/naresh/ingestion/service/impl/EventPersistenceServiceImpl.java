package com.naresh.ingestion.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naresh.ingestion.domain.EventDocument;
import com.naresh.ingestion.domain.EventEntity;
import com.naresh.ingestion.domain.EventEnvelope;
import com.naresh.ingestion.domain.EventStatus;
import com.naresh.ingestion.dto.response.EventResponse;
import com.naresh.ingestion.mapper.EventMapper;
import com.naresh.ingestion.repository.EventCassandraRepository;
import com.naresh.ingestion.repository.EventSearchRepository;
import com.naresh.ingestion.service.EventPersistenceService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class EventPersistenceServiceImpl implements EventPersistenceService {

    private static final Duration CACHE_TTL = Duration.ofHours(1);
    private static final String CACHE_KEY_PREFIX = "event:";

    private final EventCassandraRepository cassandraRepository;
    private final EventSearchRepository searchRepository;
    private final StringRedisTemplate redisTemplate;
    private final EventMapper mapper;
    private final ObjectMapper objectMapper;

    public EventPersistenceServiceImpl(EventCassandraRepository cassandraRepository,
                                       EventSearchRepository searchRepository,
                                       StringRedisTemplate redisTemplate,
                                       EventMapper mapper,
                                       ObjectMapper objectMapper) {
        this.cassandraRepository = cassandraRepository;
        this.searchRepository = searchRepository;
        this.redisTemplate = redisTemplate;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public void persist(EventEnvelope envelope) {
        Instant receivedAt = Instant.now();
        String status = envelope.replay() ? EventStatus.REPLAYED : EventStatus.PERSISTED;

        EventEntity entity = mapper.toEntity(envelope);
        entity.setStatus(status);
        entity.setReceivedAt(receivedAt);
        cassandraRepository.save(entity);

        EventDocument document = mapper.toDocument(envelope);
        document.setStatus(status);
        document.setReceivedAt(receivedAt);
        searchRepository.save(document);

        cache(entity);
    }

    private void cache(EventEntity entity) {
        try {
            EventResponse response = mapper.toResponse(entity);
            redisTemplate.opsForValue().set(
                    CACHE_KEY_PREFIX + entity.getEventId(),
                    objectMapper.writeValueAsString(response),
                    CACHE_TTL);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize event for cache", ex);
        }
    }
}
