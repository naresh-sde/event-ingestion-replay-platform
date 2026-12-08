package com.naresh.ingestion.repository;

import com.naresh.ingestion.domain.EventDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface EventSearchRepository extends ElasticsearchRepository<EventDocument, String> {

    List<EventDocument> findByEventType(String eventType);

    List<EventDocument> findBySource(String source);
}
