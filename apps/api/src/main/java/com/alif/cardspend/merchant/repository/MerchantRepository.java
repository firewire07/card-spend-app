package com.alif.cardspend.merchant.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alif.cardspend.merchant.entity.Merchant;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {

    boolean existsByGooglePlaceId(String googlePlaceId);
}
