package com.alif.cardspend.cardtransaction.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.alif.cardspend.cardtransaction.entity.CardTransaction;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, UUID>, JpaSpecificationExecutor<CardTransaction> {

    @EntityGraph(attributePaths = "merchant")
    Optional<CardTransaction> findByIdempotencyKey(String idempotencyKey);

    @EntityGraph(attributePaths = "merchant")
    Optional<CardTransaction> findWithMerchantById(UUID id);

    @Override
    @EntityGraph(attributePaths = "merchant")
    Page<CardTransaction> findAll(Specification<CardTransaction> spec, Pageable pageable);
}
