package com.naresh.ingestion.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naresh.ingestion.domain.EventDocument;
import com.naresh.ingestion.domain.EventEntity;
import com.naresh.ingestion.dto.response.EventResponse;
import com.naresh.ingestion.exception.EventNotFoundException;
import com.naresh.ingestion.mapper.EventMapper;
import com.naresh.ingestion.repository.EventCassandraRepository;
import com.naresh.ingestion.repository.EventSearchRepository;
import com.naresh.ingestion.service.EventQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class EventQueryServiceImpl implements EventQueryService {

    private static final Logger log = LoggerFactory.getLogger(EventQueryServiceImpl.class);
    private static final String CACHE_KEY_PREFIX = "event:";
    private static final Duration CACHE_TTL = Duration.ofHours(1);

    private final EventCassandraRepository cassandraRepository;
    private final EventSearchRepository searchRepository;
    private final StringRedisTemplate redisTemplate;
    private final EventMapper mapper;
    private final ObjectMapper objectMapper;

    public EventQueryServiceImpl(EventCassandraRepository cassandraRepository,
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
    public EventResponse getById(String eventId) {
        String cached = redisTemplate.opsForValue().get(CACHE_KEY_PREFIX + eventId);
        if (cached != null) {
            return deserialize(cached);
        }

        EventEntity entity = cassandraRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        EventResponse response = mapper.toResponse(entity);
        cache(response);
        return response;
    }

    @Override
    public List<EventResponse> search(String eventType, String source) {
        List<EventDocument> documents;
        if (eventType != null && !eventType.isBlank()) {
            documents = searchRepository.findByEventType(eventType);
        } else if (source != null && !source.isBlank()) {
            documents = searchRepository.findBySource(source);
        } else {
            documents = new ArrayList<>();
            searchRepository.findAll().forEach(documents::add);
        }
        return documents.stream().map(mapper::toResponse).toList();
    }

    private void cache(EventResponse response) {
        try {
            redisTemplate.opsForValue().set(
                    CACHE_KEY_PREFIX + response.eventId(),
                    objectMapper.writeValueAsString(response),
                    CACHE_TTL);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to cache event {}", response.eventId(), ex);
        }
    }

    private EventResponse deserialize(String json) {
        try {
            return objectMapper.readValue(json, EventResponse.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Corrupt cached event", ex);
        }
    }
}
