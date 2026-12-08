package com.naresh.ingestion.service;

import com.naresh.ingestion.domain.EventEnvelope;

public interface EventPersistenceService {

    void persist(EventEnvelope envelope);
}
