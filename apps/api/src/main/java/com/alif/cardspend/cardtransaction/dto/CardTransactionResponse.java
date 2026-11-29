package com.alif.cardspend.cardtransaction.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.alif.cardspend.cardtransaction.entity.TransactionStatus;

public record CardTransactionResponse(
    UUID id,
    UUID merchantId,
    String merchantName,
    String cardLast4,
    BigDecimal amount,
    String currency,
    Instant transactedAt,
    TransactionStatus status,
    Instant createdAt,
    Instant updatedAt
) {

}
