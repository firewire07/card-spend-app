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

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.TRANSACTIONS)
@RequiredArgsConstructor
public class CardTransactionController {

    private final CardTransactionService cardTransactionService;
    private final CardTransactionConversionService conversionService;

    @PostMapping
    public ResponseEntity<CardTransactionResponse> create(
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

    @GetMapping
    public PageResponse<CardTransactionResponse> list(
            @RequestParam(required = false) UUID merchantId,
            @RequestParam(required = false) @Pattern(regexp = "\\d{4}", message = "must be exactly 4 digits") String cardLast4,
            @ParameterObject @PageableDefault(size = 10, sort = "transactedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return cardTransactionService.findAll(merchantId, cardLast4, pageable);
    }

    @GetMapping("/{id}")
    public CardTransactionResponse get(@PathVariable UUID id) {
        return cardTransactionService.findById(id);
    }

    @PutMapping("/{id}/status")
    public CardTransactionResponse updateStatus(@PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request) {
        return cardTransactionService.updateStatus(id, request);
    }

    @GetMapping("/{id}/converted")
    public ConversionResponse converted(@PathVariable UUID id,
            @RequestParam(defaultValue = "MYR") @IsoCurrency String to) {
        return conversionService.convert(id, to);
    }
}
