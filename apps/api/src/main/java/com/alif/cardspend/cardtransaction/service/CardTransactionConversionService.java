package com.alif.cardspend.cardtransaction.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Currency;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.cardtransaction.dto.ConversionResponse;
import com.alif.cardspend.fx.ExchangeRate;
import com.alif.cardspend.fx.ExchangeRateProvider;

import lombok.RequiredArgsConstructor;

// Deliberately not @Transactional: the transaction is read in its own short read-only
// transaction, so no database connection is held while waiting on the rate provider.
@Service
@RequiredArgsConstructor
public class CardTransactionConversionService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kuala_Lumpur");

    private final CardTransactionService cardTransactionService;
    private final ExchangeRateProvider exchangeRateProvider;

    public ConversionResponse convert(UUID transactionId, String to) {
        CardTransactionResponse transaction = cardTransactionService.findById(transactionId);
        LocalDate date = LocalDate.ofInstant(transaction.transactedAt(), BUSINESS_ZONE);

        if (transaction.currency().equals(to)) {
            return response(transaction, to, BigDecimal.ONE, date);
        }
        ExchangeRate rate = exchangeRateProvider.rate(transaction.currency(), to, date);
        return response(transaction, to, rate.rate(), rate.rateDate());
    }

    private static ConversionResponse response(CardTransactionResponse transaction, String to, BigDecimal rate,
            LocalDate rateDate) {
        int scale = Currency.getInstance(to).getDefaultFractionDigits();
        // Convert and round to the nearest cent
        BigDecimal converted = transaction.amount().multiply(rate).setScale(scale, RoundingMode.HALF_EVEN);
        return new ConversionResponse(
                transaction.id(),
                transaction.amount(),
                transaction.currency(),
                converted,
                to,
                rate,
                rateDate);
    }
}
