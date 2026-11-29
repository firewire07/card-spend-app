package com.alif.cardspend.cardtransaction.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import com.alif.cardspend.common.exception.InvalidStateException;
import com.alif.cardspend.merchant.entity.Merchant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "card_transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardTransaction {

    private static final int AMOUNT_SCALE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false, unique = true, updatable = false)
    private Merchant merchant;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100, updatable = false)
    private String idempotencyKey;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "card_last4", nullable = false, length = 4, updatable = false)
    private String cardLast4;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;

    @JdbcTypeCode(SqlTypes.CHAR) // ISO 4217 currency code char(3) exactly not varchar
    @Column(nullable = false, length = 3, updatable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Column(name = "transacted_at", nullable = false, updatable = false)
    private Instant transactedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public CardTransaction(Merchant merchant, String idempotencyKey, String cardLast4, BigDecimal amount,
            String currency, Instant transactedAt) {
        this.merchant = merchant;
        this.idempotencyKey = idempotencyKey;
        this.cardLast4 = cardLast4;
        this.amount = amount.setScale(AMOUNT_SCALE, RoundingMode.UNNECESSARY);
        this.currency = currency;
        this.transactedAt = transactedAt;
        this.status = TransactionStatus.AUTHORISED;
    }

    public void reverse() {
        if (status != TransactionStatus.AUTHORISED) {
            throw new InvalidStateException("Only an AUTHORISED transaction can be reversed; it is " + status);
        }
        status = TransactionStatus.REVERSED;
    }

}
