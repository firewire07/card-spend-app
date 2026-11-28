package com.alif.cardspend.merchant.service;

import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alif.cardspend.common.exception.ConflictException;
import com.alif.cardspend.common.exception.NotFoundException;
import com.alif.cardspend.common.paging.PageResponse;
import com.alif.cardspend.common.paging.SortGuard;
import com.alif.cardspend.merchant.dto.CreateMerchantRequest;
import com.alif.cardspend.merchant.dto.MerchantResponse;
import com.alif.cardspend.merchant.entity.Merchant;
import com.alif.cardspend.merchant.entity.MerchantCategory;
import com.alif.cardspend.merchant.mapper.MerchantMapper;
import com.alif.cardspend.merchant.repository.MerchantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MerchantService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("createdAt", "name");
    private static final String DUPLICATE_MERCHANT = "DUPLICATE_MERCHANT";

    private final MerchantRepository merchants;
    private final MerchantMapper mapper;

    @Transactional
    public MerchantResponse create(CreateMerchantRequest request) {
        String placeId = request.googlePlaceId().trim();
        if (merchants.existsByGooglePlaceId(placeId)) {
            throw duplicate(placeId);
        }

        Merchant merchant = new Merchant(
                placeId,
                request.name(),
                request.address(),
                request.latitude(),
                request.longitude(),
                MerchantCategory.fromPlaceType(request.placeType()));

        try {
            return mapper.toResponse(merchants.saveAndFlush(merchant));
        } catch (DataIntegrityViolationException ex) {
            throw duplicate(placeId);
        }
    }

    public PageResponse<MerchantResponse> findAll(Pageable pageable) {
        Pageable safe = SortGuard.requireAllowed(pageable, SORTABLE_FIELDS);
        return PageResponse.from(merchants.findAll(safe).map(mapper::toResponse));
    }

    public MerchantResponse findById(UUID id) {
        return merchants.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Merchant", id));
    }

    private static ConflictException duplicate(String placeId) {
        return new ConflictException(DUPLICATE_MERCHANT, "Merchant already saved for place " + placeId);
    }
}