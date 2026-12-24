package com.madebywilfredo.ledger.domain.model;

import com.madebywilfredo.ledger.domain.enums.EntryType;
import com.madebywilfredo.ledger.domain.exception.DomainValidationException;
import com.madebywilfredo.ledger.domain.exception.UnbalancedJournalEntryException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class JournalEntry {
    private final UUID id;
    private final UUID paymentId;
    private final String currency;
    private final String description;
    private final List<LedgerLine> lines;
    private final Instant createdAt;

    private JournalEntry( UUID id, UUID paymentId, String currency, String description, List<LedgerLine> lines,
                          Instant createdAt){
            this.id = Objects.requireNonNull(id, "El id del asiento no puede ser nulo");
            this.paymentId = Objects.requireNonNull(paymentId, "El paymentId no puede ser nulo");
            this.currency = Objects.requireNonNull(currency, "La moneda no puede ser nula");
            this.description = description;
            this.lines = List.copyOf(Objects.requireNonNull(lines, "Las líneas no pueden ser nulas"));
            this.createdAt = Objects.requireNonNull(createdAt, "La fecha de creación no puede ser nula");
        }
    public static JournalEntry create(UUID paymentId, String currency, String description, List<LedgerLine> lines){
        if (paymentId == null) {
            throw new DomainValidationException("El paymentId no puede ser nulo.");
        }
        if (currency == null || currency.isBlank()) {
            throw new DomainValidationException("La moneda no puede ser nula ni estar en blanco.");
        }
        if (lines == null || lines.size() < 2) {
            throw new DomainValidationException("El asiento contable debe tener al menos 2 líneas.");
        }

        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (LedgerLine line : lines) {
            if (line == null) throw new DomainValidationException("La línea no puede ser nula.");
            if (line.type() == EntryType.DEBIT) {
                totalDebits = totalDebits.add(line.amount());
        } else if (line.type() == EntryType.CREDIT) {
                totalCredits = totalCredits.add(line.amount());
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new UnbalancedJournalEntryException(
                    "El asiento contable está descuadrado: débitos (" + totalDebits + ") != créditos (" + totalCredits + ")."
            );
        }

        return new JournalEntry(UUID.randomUUID(), paymentId, currency, description, lines, Instant.now()
        );
    }

    public static JournalEntry rehydrate( UUID id, UUID paymentId, String currency, String description,
                                          List<LedgerLine> lines, Instant createdAt ) {
        return new JournalEntry(id, paymentId, currency, description, lines, createdAt);
    }
    public UUID getId() {return id;}

    public UUID getPaymentId() {return paymentId;}

    public String getCurrency() {return currency;}

    public String getDescription() {return description;}

    public List<LedgerLine> getLines() {return lines;}

    public Instant getCreatedAt() {return createdAt;}}


