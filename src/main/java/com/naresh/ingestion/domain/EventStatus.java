package com.naresh.ingestion.domain;

public final class EventStatus {

    public static final String RECEIVED = "RECEIVED";
    public static final String PERSISTED = "PERSISTED";
    public static final String REPLAYED = "REPLAYED";
    public static final String FAILED = "FAILED";

    private EventStatus() {
    }
}
