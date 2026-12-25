package com.madebywilfredo.ledger.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public record RecordPaymentJournalCommand(UUID eventId, UUID paymentId, String sourceAccount,
                                          String destinationAccount, BigDecimal amount,
                                          BigDecimal taxAmount, String currency)
{

}
