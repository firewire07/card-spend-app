package com.alif.cardspend.cardtransaction.controller;

import java.net.URI;
import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.cardtransaction.dto.ConversionResponse;
import com.alif.cardspend.cardtransaction.dto.CreateCardTransactionRequest;
import com.alif.cardspend.cardtransaction.dto.UpdateStatusRequest;
import com.alif.cardspend.cardtransaction.service.CardTransactionConversionService;
import com.alif.cardspend.cardtransaction.service.CardTransactionService;
import com.alif.cardspend.cardtransaction.service.CreateOutcome;
import com.alif.cardspend.common.paging.PageResponse;
import com.alif.cardspend.common.validation.IsoCurrency;
import com.alif.cardspend.common.web.ApiHeaders;
import com.alif.cardspend.common.web.ApiPaths;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@Tag(name = "Card transactions", description = "Card spend recorded against saved merchants")
@RestController
@RequestMapping(ApiPaths.TRANSACTIONS)
@RequiredArgsConstructor
public class CardTransactionController {

    private final CardTransactionService cardTransactionService;
    private final CardTransactionConversionService conversionService;

    @Operation(summary = "Record a card transaction",
            description = """
                    Simulates the card authorisation feed: in a real bank this record would come from the card \
                    network, not from a user. Only the last 4 card digits are accepted. Safe to retry with the \
                    same Idempotency-Key: the original transaction is returned and nothing is charged twice.""")
    @ApiResponse(responseCode = "201", description = "Recorded as AUTHORISED")
    @ApiResponse(responseCode = "200", description = "Replay of an earlier request with the same key "
            + "(response header Idempotent-Replayed: true)")
    @ApiResponse(responseCode = "400", description = "Validation failed, or the Idempotency-Key header is missing")
    @ApiResponse(responseCode = "404", description = "The merchant does not exist")
    @ApiResponse(responseCode = "409", description = "The key was already used for a different request "
            + "(IDEMPOTENCY_KEY_REUSED)")
    @PostMapping
    public ResponseEntity<CardTransactionResponse> create(
            @Parameter(description = "Unique per transaction, e.g. a UUID. Reuse it only to retry the same request.")
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @NotBlank @Size(max = 100) String idempotencyKey,
            @Valid @RequestBody CreateCardTransactionRequest request) {
        CreateOutcome outcome = cardTransactionService.create(idempotencyKey.trim(), request);
        if (outcome.replayed()) {
            return ResponseEntity.ok()
                    .header(ApiHeaders.IDEMPOTENT_REPLAYED, "true")
                    .body(outcome.transaction());
        }
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(outcome.transaction().id())
                .toUri();
        return ResponseEntity.created(location).body(outcome.transaction());
    }

    @Operation(summary = "List card transactions",
            description = "10 per page, newest first. Filter by merchant and/or card last 4. "
                    + "Sortable by transactedAt or amount.")
    @ApiResponse(responseCode = "200", description = "One page of transactions")
    @ApiResponse(responseCode = "400", description = "Invalid filter or unknown sort field")
    @GetMapping
    public PageResponse<CardTransactionResponse> list(
            @RequestParam(required = false) UUID merchantId,
            @Parameter(description = "Exactly 4 digits", example = "4821")
            @RequestParam(required = false) @Pattern(regexp = "\\d{4}", message = "must be exactly 4 digits") String cardLast4,
            @ParameterObject @PageableDefault(size = 10, sort = "transactedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return cardTransactionService.findAll(merchantId, cardLast4, pageable);
    }

    @Operation(summary = "Get one card transaction")
    @ApiResponse(responseCode = "200", description = "The transaction")
    @ApiResponse(responseCode = "400", description = "The id is not a UUID")
    @ApiResponse(responseCode = "404", description = "No transaction with this id")
    @GetMapping("/{id}")
    public CardTransactionResponse get(@PathVariable UUID id) {
        return cardTransactionService.findById(id);
    }

    @Operation(summary = "Reverse a card transaction",
            description = "Only AUTHORISED -> REVERSED is allowed.")
    @ApiResponse(responseCode = "200", description = "Reversed")
    @ApiResponse(responseCode = "400", description = "Unsupported target status")
    @ApiResponse(responseCode = "404", description = "No transaction with this id")
    @ApiResponse(responseCode = "409", description = "Already reversed (INVALID_STATE), or changed by another "
            + "request at the same time (CONCURRENT_MODIFICATION)")
    @PutMapping("/{id}/status")
    public CardTransactionResponse updateStatus(@PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request) {
        return cardTransactionService.updateStatus(id, request);
    }

    @Operation(summary = "Convert a transaction to another currency",
            description = "Uses the exchange rate published for the transaction date (Kuala Lumpur time). "
                    + "On weekends and holidays the last published rate is used; rateDate shows which.")
    @ApiResponse(responseCode = "200", description = "Converted amount and the rate used")
    @ApiResponse(responseCode = "400", description = "The target is not an ISO 4217 code")
    @ApiResponse(responseCode = "404", description = "No transaction with this id")
    @ApiResponse(responseCode = "422", description = "No rate is published for this currency or date "
            + "(RATE_NOT_AVAILABLE)")
    @ApiResponse(responseCode = "502", description = "The exchange rate provider is unavailable")
    @ApiResponse(responseCode = "504", description = "The exchange rate provider did not answer in time")
    @GetMapping("/{id}/converted")
    public ConversionResponse converted(@PathVariable UUID id,
            @Parameter(description = "ISO 4217 code", example = "MYR")
            @RequestParam(defaultValue = "MYR") @IsoCurrency String to) {
        return conversionService.convert(id, to);
    }
}
