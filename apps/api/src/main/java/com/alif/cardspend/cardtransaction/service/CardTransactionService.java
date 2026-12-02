package com.alif.cardspend.cardtransaction.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.cardtransaction.dto.CreateCardTransactionRequest;
import com.alif.cardspend.cardtransaction.dto.CreateOutcome;
import com.alif.cardspend.cardtransaction.dto.UpdateStatusRequest;
import com.alif.cardspend.cardtransaction.entity.CardTransaction;
import com.alif.cardspend.cardtransaction.entity.TransactionStatus;
import com.alif.cardspend.cardtransaction.mapper.CardTransactionMapper;
import com.alif.cardspend.cardtransaction.repository.CardTransactionRepository;
import com.alif.cardspend.cardtransaction.repository.CardTransactionSpecs;
import com.alif.cardspend.common.exception.BadRequestException;
import com.alif.cardspend.common.exception.ConflictException;
import com.alif.cardspend.common.exception.NotFoundException;
import com.alif.cardspend.common.paging.PageResponse;
import com.alif.cardspend.common.paging.SortGuard;
import com.alif.cardspend.merchant.entity.Merchant;
import com.alif.cardspend.merchant.repository.MerchantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardTransactionService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("transactedAt", "amount");

    private final CardTransactionRepository transactions;
    private final MerchantRepository merchants;
    private final CardTransactionMapper mapper;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    // No transaction around this method: if the INSERT loses a race, its
    // transaction is rolled back
    // and the winner's row has to be read in a new one.
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CreateOutcome create(String idempotencyKey, CreateCardTransactionRequest request) {
        try {
            return transactionTemplate.execute(status -> insertOrReplay(idempotencyKey, request));
        } catch (DataIntegrityViolationException ex) {
            log.info("Idempotency-Key {} was inserted by a parallel request, replaying it", idempotencyKey);
            return transactionTemplate.execute(status -> transactions.findByIdempotencyKey(idempotencyKey)
                    .map(existing -> replay(existing, request))
                    .orElseThrow(() -> ex));
        }
    }

    public PageResponse<CardTransactionResponse> findAll(UUID merchantId, String cardLast4, Pageable pageable) {
        Pageable safePageable = SortGuard.requireAllowed(pageable, SORTABLE_FIELDS);
        return PageResponse.from(transactions.findAll(CardTransactionSpecs.filter(merchantId, cardLast4), safePageable)
                .map(mapper::toResponse));
    }

    public CardTransactionResponse findById(UUID id) {
        return mapper.toResponse(load(id));
    }

    @Transactional
    public CardTransactionResponse updateStatus(UUID id, UpdateStatusRequest request) {
        if (request.status() != TransactionStatus.REVERSED) {
            throw new BadRequestException("UNSUPPORTED_STATUS", "Only a change to REVERSED is supported");
        }
        CardTransaction transaction = load(id);
        transaction.reverse();
        // Flush now so a version conflict fails here and the response shows the new
        // updatedAt.
        transactions.flush();
        return mapper.toResponse(transaction);
    }

    private CreateOutcome insertOrReplay(String idempotencyKey, CreateCardTransactionRequest request) {
        Optional<CardTransaction> existing = transactions.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return replay(existing.get(), request);
        }

        Merchant merchant = merchants.findById(request.merchantId())
                .orElseThrow(() -> new NotFoundException("Merchant", request.merchantId()));
        Instant transactedAt = request.transactedAt() != null ? request.transactedAt() : clock.instant();

        CardTransaction created = transactions.saveAndFlush(new CardTransaction(
                merchant,
                idempotencyKey,
                request.cardLast4(),
                request.amount(),
                request.currency(),
                transactedAt));
        return new CreateOutcome(mapper.toResponse(created), false);
    }

    private CreateOutcome replay(CardTransaction existing, CreateCardTransactionRequest request) {
        if (!isSameRequest(existing, request)) {
            throw new ConflictException("IDEMPOTENCY_KEY_REUSED", "Idempotency-Key was already used for a different request");
        }
        return new CreateOutcome(mapper.toResponse(existing), true);
    }

    private static boolean isSameRequest(CardTransaction existing, CreateCardTransactionRequest request) {
        return existing.getMerchant().getId().equals(request.merchantId())
                && existing.getCardLast4().equals(request.cardLast4())
                && existing.getAmount().compareTo(request.amount()) == 0
                && existing.getCurrency().equals(request.currency());
    }

    private CardTransaction load(UUID id) {
        return transactions.findWithMerchantById(id)
                .orElseThrow(() -> new NotFoundException("Card transaction", id));
    }
}
