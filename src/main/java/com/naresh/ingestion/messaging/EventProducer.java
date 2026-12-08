package com.naresh.ingestion.messaging;

import com.naresh.ingestion.constant.KafkaTopics;
import com.naresh.ingestion.domain.EventEnvelope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventProducer {

    private static final Logger log = LoggerFactory.getLogger(EventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(EventEnvelope envelope) {
        kafkaTemplate.send(KafkaTopics.EVENTS_INGEST, envelope.eventId(), envelope)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish event {}", envelope.eventId(), ex);
                    } else {
                        log.debug("Published event {} to partition {}",
                                envelope.eventId(), result.getRecordMetadata().partition());
                    }
                });
    }
}
