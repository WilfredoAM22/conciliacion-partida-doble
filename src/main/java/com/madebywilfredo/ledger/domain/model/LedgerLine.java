package com.madebywilfredo.ledger.domain.model;

import com.madebywilfredo.ledger.domain.enums.EntryType;
import com.madebywilfredo.ledger.domain.exception.DomainValidationException;

import java.math.BigDecimal;

public record LedgerLine(String accountCode, EntryType type, BigDecimal amount) {

    public LedgerLine{
        if (accountCode == null || accountCode.isBlank()) {
            throw new DomainValidationException("El código de cuenta (accountCode) no puede ser nulo ni estar en blanco.");
        }
        if (type == null) {
            throw new DomainValidationException("El tipo de movimiento (type) no puede ser nulo.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("El monto (amount) debe ser estrictamente mayor que cero.");
        }accountCode = accountCode.trim();

    }
}
