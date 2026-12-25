package com.madebywilfredo.ledger.application.port.out;

import com.madebywilfredo.ledger.domain.model.JournalEntry;

public interface JournalEntryRepository {
    JournalEntry save(JournalEntry entry);
}
