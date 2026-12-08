package com.naresh.ingestion.messaging;

import com.naresh.ingestion.constant.KafkaTopics;
import com.naresh.ingestion.domain.EventEnvelope;
import com.naresh.ingestion.service.EventPersistenceService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventConsumer {

    private final EventPersistenceService persistenceService;

    public EventConsumer(EventPersistenceService persistenceService) {
        this.persistenceService = persistenceService;
    }

    @KafkaListener(topics = KafkaTopics.EVENTS_INGEST)
    public void onEvent(EventEnvelope envelope) {
        persistenceService.persist(envelope);
    }
}
