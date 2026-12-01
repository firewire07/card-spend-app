package com.alif.cardspend.cardtransaction.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.cardtransaction.entity.TransactionStatus;
import com.alif.cardspend.cardtransaction.service.CardTransactionConversionService;
import com.alif.cardspend.cardtransaction.service.CardTransactionService;
import com.alif.cardspend.cardtransaction.service.CreateOutcome;
import com.alif.cardspend.common.exception.NotFoundException;
import com.alif.cardspend.common.exception.UpstreamUnavailableException;
import com.alif.cardspend.support.SignedInWebMvc;
import com.alif.cardspend.support.TestData;

@WebMvcTest(CardTransactionController.class)
@Import(SignedInWebMvc.class)
class CardTransactionControllerTest {

    private static final String VALID_BODY = """
            {"merchantId":"11111111-1111-1111-1111-111111111111","cardLast4":"4821","amount":12.50,"currency":"MYR"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CardTransactionService cardTransactionService;
    @MockitoBean
    private CardTransactionConversionService conversionService;

    @Test
    void createReturns201WithLocation() throws Exception {
        when(cardTransactionService.create(eq("key-1"), any())).thenReturn(new CreateOutcome(response(), false));

        mockMvc.perform(post("/api/v1/transactions")
                        .header("Idempotency-Key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/transactions/" + TestData.TRANSACTION_ID)))
                .andExpect(jsonPath("$.status").value("AUTHORISED"));
    }

    @Test
    void replayedCreateReturns200WithReplayHeader() throws Exception {
        when(cardTransactionService.create(eq("key-1"), any())).thenReturn(new CreateOutcome(response(), true));

        mockMvc.perform(post("/api/v1/transactions")
                        .header("Idempotency-Key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(header().string("Idempotent-Replayed", "true"));
    }

    @Test
    void createWithoutIdempotencyKeyIs400() throws Exception {
        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MISSING_HEADER"));
        verifyNoInteractions(cardTransactionService);
    }

    @Test
    void createWithFullCardNumberIs400WithFieldViolation() throws Exception {
        String body = VALID_BODY.replace("\"4821\"", "\"4111111111111111\"");

        mockMvc.perform(post("/api/v1/transactions")
                        .header("Idempotency-Key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("cardLast4"));
        verifyNoInteractions(cardTransactionService);
    }

    @Test
    void unknownTransactionIs404WithCorrelationId() throws Exception {
        UUID id = UUID.randomUUID();
        when(cardTransactionService.findById(id)).thenThrow(new NotFoundException("Card transaction", id));

        mockMvc.perform(get("/api/v1/transactions/{id}", id).header("X-Correlation-Id", "test-404"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Correlation-Id", "test-404"))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.correlationId").value("test-404"));
    }

    @Test
    void invalidTargetCurrencyIs400() throws Exception {
        mockMvc.perform(get("/api/v1/transactions/{id}/converted", TestData.TRANSACTION_ID).param("to", "myr"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(conversionService);
    }

    @Test
    void upstreamFailureIs502() throws Exception {
        when(conversionService.convert(TestData.TRANSACTION_ID, "MYR"))
                .thenThrow(new UpstreamUnavailableException("Exchange rate provider", new RuntimeException("down")));

        mockMvc.perform(get("/api/v1/transactions/{id}/converted", TestData.TRANSACTION_ID))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("UPSTREAM_UNAVAILABLE"));
    }

    @Test
    void listDefaultsToTenNewestFirstAndCapsThePageSize() throws Exception {
        when(cardTransactionService.findAll(any(), any(), any())).thenReturn(null);

        mockMvc.perform(get("/api/v1/transactions").param("size", "500"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(cardTransactionService).findAll(any(), any(), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageable.getValue().getSort().getOrderFor("transactedAt").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    private static CardTransactionResponse response() {
        return new CardTransactionResponse(TestData.TRANSACTION_ID, TestData.MERCHANT_ID, "Kopi Corner", "4821",
                new BigDecimal("12.50"), "MYR", TestData.TRANSACTED_AT, TransactionStatus.AUTHORISED,
                TestData.TRANSACTED_AT, TestData.TRANSACTED_AT);
    }
}
