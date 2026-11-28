package com.alif.cardspend.merchant.mapper;

import org.mapstruct.Mapper;

import com.alif.cardspend.common.mapping.CentralMapperConfig;
import com.alif.cardspend.merchant.dto.MerchantResponse;
import com.alif.cardspend.merchant.entity.Merchant;

@Mapper(config = CentralMapperConfig.class)
public interface MerchantMapper {

    MerchantResponse toResponse(Merchant merchant);
}