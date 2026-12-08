package com.naresh.ingestion.config;

import com.naresh.ingestion.constant.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic eventsIngestTopic() {
        return TopicBuilder.name(KafkaTopics.EVENTS_INGEST)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic eventsDlqTopic() {
        return TopicBuilder.name(KafkaTopics.EVENTS_DLQ)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
