package com.alif.cardspend.cardtransaction.dto;

import com.alif.cardspend.cardtransaction.entity.TransactionStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
    @NotNull TransactionStatus status
) {

}
