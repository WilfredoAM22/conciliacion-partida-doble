package com.madebywilfredo.ledger.application.service;

import com.madebywilfredo.ledger.application.port.in.RecordPaymentJournalCommand;
import com.madebywilfredo.ledger.application.port.out.JournalEntryRepository;
import com.madebywilfredo.ledger.application.port.out.ProcessedEventRepository;
import com.madebywilfredo.ledger.domain.enums.EntryType;
import com.madebywilfredo.ledger.domain.model.JournalEntry;
import com.madebywilfredo.ledger.domain.model.LedgerLine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class RecordPaymentJournalServiceTest {
    @Mock
    private ProcessedEventRepository processedEventRepository;
@Mock
private JournalEntryRepository journalEntryRepository;
@InjectMocks
private RecordPaymentJournalService service;

    @Test
    void shouldRecordBalancedThreeLineJournalEntryWhenEventIsNew (){
        UUID eventId = UUID.randomUUID();
        UUID paymentId = UUID.randomUUID();
        Instant occurredAt = Instant.now();
        var command = new RecordPaymentJournalCommand(
                eventId, paymentId,
                "ACC-001", "ACC-002",
                new BigDecimal("100.00"),
                new BigDecimal("0.20"), "DOP"
        );
        when(processedEventRepository.existsByEventId(eventId)).thenReturn(false);
        service.recordPaymentJournal(command);
        ArgumentCaptor<JournalEntry> entryCaptor = ArgumentCaptor.forClass(JournalEntry.class);
        verify(journalEntryRepository).save(entryCaptor.capture());
        JournalEntry savedEntry = entryCaptor.getValue();
        List<LedgerLine> lines = savedEntry.getLines();

        assertAll(
                () -> assertNotNull(savedEntry.getId()),
                () -> assertEquals(paymentId, savedEntry.getPaymentId()),
                () -> assertEquals("DOP", savedEntry.getCurrency()),
                () -> assertEquals(3, lines.size()),
                () -> assertTrue(hasLine(lines, "ACC-001", EntryType.DEBIT, new BigDecimal("100.20"))),
                () -> assertTrue(hasLine(lines, "ACC-002", EntryType.CREDIT, new BigDecimal("100.00"))),
                () -> assertTrue(hasLine(lines, "TAX-PAYABLE-ACCOUNT", EntryType.CREDIT, new BigDecimal("0.20")))
        );

        verify(processedEventRepository).markEventAsProcessed(eventId);
    }
    private boolean hasLine(List<LedgerLine> lines, String account, EntryType type, BigDecimal amount) {
        return lines.stream() .anyMatch(line ->
                line.accountCode().equals(account) && line.type() == type
                        && line.amount().compareTo(amount) == 0);
    }
    @Test
    void shouldIgnoreDuplicateEventWhenAlreadyProcessed (){
        var eventId = UUID.randomUUID();
        var paymentId = UUID.randomUUID();
        var command = new RecordPaymentJournalCommand(
                eventId, paymentId,
                "ACC-001", "ACC-002",
                new BigDecimal("100.00"),
                new BigDecimal("0.20"), "DOP"
        );
        when(processedEventRepository.existsByEventId(eventId)).thenReturn(true);
        service.recordPaymentJournal(command);
        verify(journalEntryRepository, never()).save(any());
        verify(processedEventRepository, never()).markEventAsProcessed(any());
    }
}
