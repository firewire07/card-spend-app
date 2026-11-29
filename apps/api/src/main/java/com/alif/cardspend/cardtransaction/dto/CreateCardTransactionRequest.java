package com.alif.cardspend.cardtransaction.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.alif.cardspend.common.validation.IsoCurrency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

public record CreateCardTransactionRequest(
    @NotNull UUID merchantId,
    @NotNull @Pattern(regexp = "\\d{4}", message = "must be exactly 4 digits") String cardLast4,
    @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
    @NotNull @IsoCurrency String currency,
    @PastOrPresent Instant transactedAt
) {}