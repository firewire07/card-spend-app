package com.alif.cardspend.cardtransaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ConversionResponse(
        UUID transactionId,
        BigDecimal amount,
        String currency,
        BigDecimal convertedAmount,
        String convertedCurrency,
        BigDecimal rate,
        LocalDate rateDate) {
}
