package com.alif.cardspend.cardtransaction.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.cardtransaction.dto.ConversionResponse;
import com.alif.cardspend.cardtransaction.entity.TransactionStatus;
import com.alif.cardspend.fx.ExchangeRate;
import com.alif.cardspend.fx.ExchangeRateProvider;
import com.alif.cardspend.support.TestData;

@ExtendWith(MockitoExtension.class)
class CardTransactionConversionServiceTest {

    @Mock
    private CardTransactionService cardTransactionService;
    @Mock
    private ExchangeRateProvider exchangeRateProvider;
    @InjectMocks
    private CardTransactionConversionService conversionService;

    @Test
    void convertsWithTheRateOfTheTransactionDate() {
        givenTransaction("4.20", "USD", TestData.TRANSACTED_AT);
        LocalDate date = LocalDate.parse("2026-11-03");
        when(exchangeRateProvider.rate("USD", "MYR", date))
                .thenReturn(new ExchangeRate("USD", "MYR", new BigDecimal("4.077"), date));

        ConversionResponse response = conversionService.convert(TestData.TRANSACTION_ID, "MYR");

        // 4.20 x 4.077 = 17.1234, rounded to 2 places for MYR.
        assertThat(response.convertedAmount()).isEqualByComparingTo("17.12").hasScaleOf(2);
        assertThat(response.rate()).isEqualByComparingTo("4.077");
        assertThat(response.rateDate()).isEqualTo(date);
    }

    @Test
    void usesTheMalaysianDateNotTheUtcDate() {
        // 17:30 UTC on 2 Nov is already 01:30 on 3 Nov in Kuala Lumpur.
        givenTransaction("10.00", "USD", Instant.parse("2026-11-02T17:30:00Z"));
        LocalDate klDate = LocalDate.parse("2026-11-03");
        when(exchangeRateProvider.rate("USD", "MYR", klDate))
                .thenReturn(new ExchangeRate("USD", "MYR", new BigDecimal("4.0"), klDate));

        conversionService.convert(TestData.TRANSACTION_ID, "MYR");

        verify(exchangeRateProvider).rate("USD", "MYR", klDate);
    }

    @Test
    void usesTheTargetCurrencyDecimalPlaces() {
        givenTransaction("10.00", "USD", TestData.TRANSACTED_AT);
        when(exchangeRateProvider.rate(any(), any(), any()))
                .thenReturn(new ExchangeRate("USD", "JPY", new BigDecimal("153.456"), LocalDate.parse("2026-11-03")));

        ConversionResponse response = conversionService.convert(TestData.TRANSACTION_ID, "JPY");

        // JPY has no minor unit: 1534.56 becomes 1535.
        assertThat(response.convertedAmount()).isEqualByComparingTo("1535").hasScaleOf(0);
    }

    @Test
    void sameCurrencyNeedsNoProviderCall() {
        givenTransaction("12.50", "MYR", TestData.TRANSACTED_AT);

        ConversionResponse response = conversionService.convert(TestData.TRANSACTION_ID, "MYR");

        assertThat(response.convertedAmount()).isEqualByComparingTo("12.50");
        assertThat(response.rate()).isEqualByComparingTo("1");
        verifyNoInteractions(exchangeRateProvider);
    }

    private void givenTransaction(String amount, String currency, Instant transactedAt) {
        when(cardTransactionService.findById(TestData.TRANSACTION_ID)).thenReturn(new CardTransactionResponse(
                TestData.TRANSACTION_ID, TestData.MERCHANT_ID, "Kopi Corner", "4821", new BigDecimal(amount),
                currency, transactedAt, TransactionStatus.AUTHORISED, transactedAt, transactedAt));
    }
}
