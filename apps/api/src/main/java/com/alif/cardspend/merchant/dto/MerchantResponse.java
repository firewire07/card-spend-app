package com.alif.cardspend.merchant.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.alif.cardspend.merchant.entity.MerchantCategory;

public record MerchantResponse(
        UUID id,
        String googlePlaceId,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        MerchantCategory category,
        Instant createdAt) {
}