package com.alif.cardspend.cardtransaction.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.alif.cardspend.common.exception.InvalidStateException;
import com.alif.cardspend.support.TestData;

class CardTransactionTest {

    @Test
    void newTransactionIsAuthorised() {
        CardTransaction transaction = TestData.transaction("12.5", "MYR");

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.AUTHORISED);
        assertThat(transaction.getAmount()).isEqualByComparingTo("12.50").hasScaleOf(2);
    }

    @Test
    void reverseMovesAuthorisedToReversed() {
        CardTransaction transaction = TestData.transaction("12.50", "MYR");

        transaction.reverse();

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.REVERSED);
    }

    @Test
    void reversingTwiceIsRejected() {
        CardTransaction transaction = TestData.transaction("12.50", "MYR");
        transaction.reverse();

        assertThatThrownBy(transaction::reverse).isInstanceOf(InvalidStateException.class);
    }

    @Test
    void moneyIsNeverRoundedSilently() {
        assertThatThrownBy(() -> TestData.transaction("12.505", "MYR")).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void amountKeepsItsValue() {
        assertThat(TestData.transaction("0.01", "MYR").getAmount()).isEqualTo(new BigDecimal("0.01"));
    }
}
