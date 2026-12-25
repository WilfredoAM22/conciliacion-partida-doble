package com.madebywilfredo.ledger.application.port.in;

public interface RecordPaymentJournalUseCase {
    void recordPaymentJournal(RecordPaymentJournalCommand command);
}
