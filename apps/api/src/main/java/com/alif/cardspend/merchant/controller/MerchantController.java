package com.alif.cardspend.merchant.controller;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.alif.cardspend.common.paging.PageResponse;
import com.alif.cardspend.common.web.ApiPaths;
import com.alif.cardspend.merchant.dto.CreateMerchantRequest;
import com.alif.cardspend.merchant.dto.MerchantResponse;
import com.alif.cardspend.merchant.service.MerchantService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Merchants", description = "Shops and ATMs saved from the map")
@RestController
@RequestMapping(ApiPaths.MERCHANTS)
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @Operation(summary = "Save a merchant",
            description = "Saves a place picked from Google Places. The category is derived from the place type.")
    @ApiResponse(responseCode = "201", description = "Saved; the Location header points to the new merchant")
    @ApiResponse(responseCode = "400", description = "Validation failed or the body is malformed")
    @ApiResponse(responseCode = "409", description = "This Google place is already saved (DUPLICATE_MERCHANT)")
    @PostMapping
    public ResponseEntity<MerchantResponse> create(@Valid @RequestBody CreateMerchantRequest request) {
        MerchantResponse created = merchantService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "List saved merchants",
            description = "10 per page, newest first. Sortable by createdAt or name.")
    @ApiResponse(responseCode = "200", description = "One page of merchants")
    @ApiResponse(responseCode = "400", description = "Unknown sort field (INVALID_SORT)")
    @GetMapping
    public PageResponse<MerchantResponse> list(
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return merchantService.findAll(pageable);
    }

    @Operation(summary = "Get one merchant")
    @ApiResponse(responseCode = "200", description = "The merchant")
    @ApiResponse(responseCode = "400", description = "The id is not a UUID")
    @ApiResponse(responseCode = "404", description = "No merchant with this id")
    @GetMapping("/{id}")
    public MerchantResponse get(@PathVariable UUID id) {
        return merchantService.findById(id);
    }
}
