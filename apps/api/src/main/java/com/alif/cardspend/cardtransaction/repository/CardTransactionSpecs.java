package com.alif.cardspend.cardtransaction.repository;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.alif.cardspend.cardtransaction.entity.CardTransaction;

public final class CardTransactionSpecs {

    private CardTransactionSpecs() {}

    public static Specification<CardTransaction> filter(UUID merchantId, String cardLast4) {
        Specification<CardTransaction> spec = Specification.unrestricted();

        if (merchantId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("merchant").get("id"), merchantId));
        }

        if (cardLast4 != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("cardLast4"), cardLast4));
        }

        return spec;
    }
}
