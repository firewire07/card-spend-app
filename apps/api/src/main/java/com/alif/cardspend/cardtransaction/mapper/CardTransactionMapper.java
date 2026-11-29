package com.alif.cardspend.cardtransaction.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.alif.cardspend.cardtransaction.entity.CardTransaction;
import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;
import com.alif.cardspend.common.mapping.CentralMapperConfig;

@Mapper(config = CentralMapperConfig.class)
public interface CardTransactionMapper {

    @Mapping(target = "merchantId", source = "merchant.id")
    @Mapping(target = "merchantName", source = "merchant.name")
    CardTransactionResponse toResponse(CardTransaction transaction);
}
