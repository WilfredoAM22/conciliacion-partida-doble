package com.madebywilfredo.ledger.domain.model;

import com.madebywilfredo.ledger.domain.enums.EntryType;
import com.madebywilfredo.ledger.domain.exception.DomainValidationException;
import com.madebywilfredo.ledger.domain.exception.UnbalancedJournalEntryException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

public class JournalEntryTest {
    @Test
    void shouldCreateBalancedJournalEntry() {
        UUID paymentId = UUID.randomUUID();
        String currency = "DOP";
        String description = "Payment";
        List<LedgerLine> lines =List.of(
                new LedgerLine("ACC-001", EntryType.DEBIT, new BigDecimal("100.20")),
                new LedgerLine("ACC-002", EntryType.CREDIT, new BigDecimal("100.00")),
                new LedgerLine("TAX-PAYABLE-ACCOUNT", EntryType.CREDIT, new BigDecimal("0.20"))
        );
        JournalEntry entry = JournalEntry.create(paymentId, currency, description, lines);

        assertAll(
                () -> assertNotNull(entry.getId(), "El ID del asiento contable no puede ser nulo"),
                () -> assertEquals(paymentId, entry.getPaymentId(), "El paymentId debe coincidir"),
                () -> assertEquals(3, entry.getLines().size(), "El asiento debe contener exactamente 3 líneas"),
                () -> assertThrows(
                        UnsupportedOperationException.class,
                        () -> entry.getLines().clear(),
                        "La lista de líneas debe ser inmutable"
                )
        );
    }
    @Test
    void shouldThrowExceptionWhenDebitsDoNotEqualCredits (){
        UUID paymentId = UUID.randomUUID();
        String currency = "DOP";
        String description = "Unbalanced payment settlement";
        List<LedgerLine> lines = List.of(
                new LedgerLine("ACC-001", EntryType.DEBIT, new BigDecimal("100.20")),
                new LedgerLine("ACC-002", EntryType.CREDIT, new BigDecimal("100.00"))
        );
        assertThrows(UnbalancedJournalEntryException.class,
                () -> JournalEntry.create(paymentId, currency, description, lines),
                "El asiento debe tener un balance de cero");
    }
    @Test
    void shouldThrowExceptionWhenEntryHasLessThanTwoLines (){
        UUID paymentId = UUID.randomUUID();
        String currency = "DOP";
        String description = "Unbalanced payment settlement";
        List<LedgerLine> lines = List.of(
                new LedgerLine("ACC-001", EntryType.DEBIT, new BigDecimal("100.20"))
        );
        assertThrows(DomainValidationException.class,
                () -> JournalEntry.create(paymentId, currency, description, lines),
                "El asiento debe tener al menos dos líneas");
    }

    @Test
    void shouldThrowExceptionWhenLedgerLineAmountIsZeroOrNegative (){
        String accountCode = "ACC-001";
        EntryType type = EntryType.DEBIT;
        BigDecimal zeroAmount = BigDecimal.ZERO;
        BigDecimal negativeAmount = new BigDecimal("-5.00");
        assertAll(
                () -> assertThrows(
                        DomainValidationException.class,
                        () -> new LedgerLine(accountCode, type, zeroAmount),
                        "Debe rechazar un monto igual a cero"
                ),
                () -> assertThrows(
                        DomainValidationException.class,
                        () -> new LedgerLine(accountCode, type, negativeAmount),
                        "Debe rechazar un monto negativo"
                )
        );
    }
}


//SEGUNDO MICROSERVICIO ESPERO NO TERMINARLO EN TRES MESES ATT: WILFREDO