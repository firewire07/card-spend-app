package com.alif.cardspend.cardtransaction.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.cardtransaction.entity.TransactionStatus;
import com.alif.cardspend.support.TestData;

class CardTransactionMapperTest {

    private final CardTransactionMapper mapper = Mappers.getMapper(CardTransactionMapper.class);

    @Test
    void flattensMerchantIntoResponse() {
        CardTransactionResponse response = mapper.toResponse(TestData.transaction("12.50", "MYR"));

        assertThat(response.id()).isEqualTo(TestData.TRANSACTION_ID);
        assertThat(response.merchantId()).isEqualTo(TestData.MERCHANT_ID);
        assertThat(response.merchantName()).isEqualTo("Kopi Corner");
        assertThat(response.cardLast4()).isEqualTo("4821");
        assertThat(response.amount()).isEqualByComparingTo("12.50");
        assertThat(response.currency()).isEqualTo("MYR");
        assertThat(response.status()).isEqualTo(TransactionStatus.AUTHORISED);
        assertThat(response.transactedAt()).isEqualTo(TestData.TRANSACTED_AT);
    }
}
