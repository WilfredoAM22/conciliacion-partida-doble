package com.madebywilfredo.ledger.application.service;

import com.madebywilfredo.ledger.application.port.in.RecordPaymentJournalCommand;
import com.madebywilfredo.ledger.application.port.in.RecordPaymentJournalUseCase;
import com.madebywilfredo.ledger.application.port.out.JournalEntryRepository;
import com.madebywilfredo.ledger.application.port.out.ProcessedEventRepository;
import com.madebywilfredo.ledger.domain.enums.EntryType;
import com.madebywilfredo.ledger.domain.exception.DomainValidationException;
import com.madebywilfredo.ledger.domain.model.JournalEntry;
import com.madebywilfredo.ledger.domain.model.LedgerLine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RecordPaymentJournalService implements RecordPaymentJournalUseCase {

    private final JournalEntryRepository journalEntryRepository;
    private final ProcessedEventRepository processedEventRepository;
    private static final String TAX_PAYABLE_ACCOUNT = "TAX-PAYABLE-ACCOUNT";
    private static final String DEFAULT_DESCRIPTION = "Payment";

    public RecordPaymentJournalService(JournalEntryRepository journalEntryRepository,
                                       ProcessedEventRepository processedEventRepository) {
        this.journalEntryRepository = Objects.requireNonNull(journalEntryRepository);
        this.processedEventRepository = Objects.requireNonNull(processedEventRepository);
    }
@Override


  public void recordPaymentJournal(RecordPaymentJournalCommand command) {
        Objects.requireNonNull(command, "Command cannot be null");

        if (processedEventRepository.existsByEventId(command.eventId())){ return; }

    if (command.amount() == null){ throw new DomainValidationException("Amount cannot be null");}

    BigDecimal tax = command.taxAmount() != null ? command.taxAmount() : BigDecimal.ZERO;


    List<LedgerLine> lines = new ArrayList<>();
    lines.add(new LedgerLine(command.sourceAccount(), EntryType.DEBIT, command.amount().add(tax)));
    lines.add(new LedgerLine(command.destinationAccount(), EntryType.CREDIT, command.amount()));

    if (tax.compareTo(BigDecimal.ZERO) > 0){
        lines.add(new LedgerLine(TAX_PAYABLE_ACCOUNT, EntryType.CREDIT, tax));}


        JournalEntry entry = JournalEntry.create(
                command.paymentId(),
                command.currency(),
                DEFAULT_DESCRIPTION,
                lines
        );
        journalEntryRepository.save(entry);
        processedEventRepository.markEventAsProcessed(command.eventId());


    }





    }

