package com.madebywilfredo.ledger.application.port.out;

import java.util.UUID;

public interface ProcessedEventRepository {
    boolean existsByEventId(UUID eventId);

    void markEventAsProcessed(UUID eventId);
}