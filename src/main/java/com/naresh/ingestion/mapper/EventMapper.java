package com.naresh.ingestion.mapper;

import com.naresh.ingestion.domain.EventDocument;
import com.naresh.ingestion.domain.EventEntity;
import com.naresh.ingestion.domain.EventEnvelope;
import com.naresh.ingestion.dto.response.EventResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    EventEntity toEntity(EventEnvelope envelope);

    EventDocument toDocument(EventEnvelope envelope);

    EventEnvelope toEnvelope(EventEntity entity);

    EventResponse toResponse(EventEntity entity);

    EventResponse toResponse(EventDocument document);
}
