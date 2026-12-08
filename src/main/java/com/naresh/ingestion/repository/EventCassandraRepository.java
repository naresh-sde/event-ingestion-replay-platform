package com.naresh.ingestion.repository;

import com.naresh.ingestion.domain.EventEntity;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;

import java.time.Instant;
import java.util.List;

public interface EventCassandraRepository extends CassandraRepository<EventEntity, String> {

    @Query("SELECT * FROM events WHERE occurred_at >= ?0 AND occurred_at <= ?1 ALLOW FILTERING")
    List<EventEntity> findByOccurredAtBetween(Instant from, Instant to);
}
