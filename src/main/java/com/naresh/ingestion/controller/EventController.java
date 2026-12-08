package com.naresh.ingestion.controller;

import com.naresh.ingestion.constant.ApiPaths;
import com.naresh.ingestion.dto.request.IngestEventRequest;
import com.naresh.ingestion.dto.response.EventResponse;
import com.naresh.ingestion.dto.response.IngestEventResponse;
import com.naresh.ingestion.service.EventIngestionService;
import com.naresh.ingestion.service.EventQueryService;
import com.naresh.ingestion.web.CorrelationIdFilter;
import jakarta.validation.Valid;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.EVENTS)
public class EventController {

    private final EventIngestionService ingestionService;
    private final EventQueryService queryService;

    public EventController(EventIngestionService ingestionService, EventQueryService queryService) {
        this.ingestionService = ingestionService;
        this.queryService = queryService;
    }

    @PostMapping
    public ResponseEntity<IngestEventResponse> ingest(@Valid @RequestBody IngestEventRequest request) {
        IngestEventResponse response = ingestionService.ingest(request, MDC.get(CorrelationIdFilter.MDC_KEY));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{eventId}")
    public EventResponse getById(@PathVariable String eventId) {
        return queryService.getById(eventId);
    }

    @GetMapping
    public List<EventResponse> search(@RequestParam(required = false) String type,
                                      @RequestParam(required = false) String source) {
        return queryService.search(type, source);
    }
}
