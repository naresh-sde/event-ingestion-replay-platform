package com.naresh.ingestion.service;

import com.naresh.ingestion.dto.response.EventResponse;

import java.util.List;

public interface EventQueryService {

    EventResponse getById(String eventId);

    List<EventResponse> search(String eventType, String source);
}
