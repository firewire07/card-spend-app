package com.alif.cardspend.cardtransaction.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import com.alif.cardspend.cardtransaction.dto.CreateCardTransactionRequest;
import com.alif.cardspend.cardtransaction.dto.CreateOutcome;
import com.alif.cardspend.cardtransaction.dto.UpdateStatusRequest;
import com.alif.cardspend.cardtransaction.entity.CardTransaction;
import com.alif.cardspend.cardtransaction.entity.TransactionStatus;
import com.alif.cardspend.cardtransaction.mapper.CardTransactionMapper;
import com.alif.cardspend.cardtransaction.repository.CardTransactionRepository;
import com.alif.cardspend.common.exception.BadRequestException;
import com.alif.cardspend.common.exception.ConflictException;
import com.alif.cardspend.common.exception.InvalidStateException;
import com.alif.cardspend.common.exception.NotFoundException;
import com.alif.cardspend.merchant.repository.MerchantRepository;
import com.alif.cardspend.support.TestData;

@ExtendWith(MockitoExtension.class)
class CardTransactionServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-29T08:00:00Z");
    private static final String KEY = "key-1";

    @Mock
    private CardTransactionRepository transactions;
    @Mock
    private MerchantRepository merchants;
    @Mock
    private TransactionTemplate transactionTemplate;

    private CardTransactionService service;

    @BeforeEach
    void setUp() {
        // Run the callback straight away, as a real TransactionTemplate would inside a transaction.
        // Lenient because only the create tests go through the template.
        lenient().when(transactionTemplate.execute(any())).thenAnswer(
                invocation -> invocation.<TransactionCallback<?>>getArgument(0).doInTransaction(null));
        CardTransactionMapper mapper = Mappers.getMapper(CardTransactionMapper.class);
        service = new CardTransactionService(transactions, merchants, mapper, transactionTemplate,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createSavesNewTransactionWithClockTimeWhenNoTimeGiven() {
        when(transactions.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(merchants.findById(TestData.MERCHANT_ID)).thenReturn(Optional.of(TestData.merchant()));
        when(transactions.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateOutcome outcome = service.create(KEY, request("12.50", null));

        assertThat(outcome.replayed()).isFalse();
        ArgumentCaptor<CardTransaction> saved = ArgumentCaptor.forClass(CardTransaction.class);
        verify(transactions).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getTransactedAt()).isEqualTo(NOW);
        assertThat(saved.getValue().getIdempotencyKey()).isEqualTo(KEY);
        assertThat(saved.getValue().getStatus()).isEqualTo(TransactionStatus.AUTHORISED);
    }

    @Test
    void createWithSameKeyAndSameBodyReplaysTheOriginal() {
        when(transactions.findByIdempotencyKey(KEY)).thenReturn(Optional.of(TestData.transaction("12.50", "MYR")));

        // 12.5 and 12.50 are the same amount.
        CreateOutcome outcome = service.create(KEY, request("12.5", null));

        assertThat(outcome.replayed()).isTrue();
        assertThat(outcome.transaction().id()).isEqualTo(TestData.TRANSACTION_ID);
        verify(transactions, never()).saveAndFlush(any());
    }

    @Test
    void createWithSameKeyAndDifferentBodyIsRejected() {
        when(transactions.findByIdempotencyKey(KEY)).thenReturn(Optional.of(TestData.transaction("12.50", "MYR")));

        assertThatThrownBy(() -> service.create(KEY, request("99.00", null)))
                .isInstanceOf(ConflictException.class)
                .hasFieldOrPropertyWithValue("code", "IDEMPOTENCY_KEY_REUSED");
    }

    @Test
    void createThatLosesARaceReplaysTheWinner() {
        when(transactions.findByIdempotencyKey(KEY))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(TestData.transaction("12.50", "MYR")));
        when(merchants.findById(TestData.MERCHANT_ID)).thenReturn(Optional.of(TestData.merchant()));
        when(transactions.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

        CreateOutcome outcome = service.create(KEY, request("12.50", null));

        assertThat(outcome.replayed()).isTrue();
        assertThat(outcome.transaction().id()).isEqualTo(TestData.TRANSACTION_ID);
    }

    @Test
    void createForUnknownMerchantIsNotFound() {
        when(transactions.findByIdempotencyKey(KEY)).thenReturn(Optional.empty());
        when(merchants.findById(TestData.MERCHANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(KEY, request("12.50", null))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateStatusReversesAndFlushes() {
        when(transactions.findWithMerchantById(TestData.TRANSACTION_ID))
                .thenReturn(Optional.of(TestData.transaction("12.50", "MYR")));

        var response = service.updateStatus(TestData.TRANSACTION_ID, new UpdateStatusRequest(TransactionStatus.REVERSED));

        assertThat(response.status()).isEqualTo(TransactionStatus.REVERSED);
        verify(transactions).flush();
    }

    @Test
    void updateStatusToAuthorisedIsNotSupported() {
        assertThatThrownBy(() -> service.updateStatus(TestData.TRANSACTION_ID,
                new UpdateStatusRequest(TransactionStatus.AUTHORISED)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void reversingAReversedTransactionIsRejected() {
        CardTransaction reversed = TestData.transaction("12.50", "MYR");
        reversed.reverse();
        when(transactions.findWithMerchantById(TestData.TRANSACTION_ID)).thenReturn(Optional.of(reversed));

        assertThatThrownBy(() -> service.updateStatus(TestData.TRANSACTION_ID,
                new UpdateStatusRequest(TransactionStatus.REVERSED)))
                .isInstanceOf(InvalidStateException.class);
        verify(transactions, never()).flush();
    }

    @Test
    void findByIdForUnknownIdIsNotFound() {
        UUID id = UUID.randomUUID();
        when(transactions.findWithMerchantById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(NotFoundException.class);
    }

    private static CreateCardTransactionRequest request(String amount, Instant transactedAt) {
        return new CreateCardTransactionRequest(TestData.MERCHANT_ID, "4821", new BigDecimal(amount), "MYR",
                transactedAt);
    }
}
