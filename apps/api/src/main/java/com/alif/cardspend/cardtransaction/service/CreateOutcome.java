package com.alif.cardspend.cardtransaction.service;

import com.alif.cardspend.cardtransaction.dto.CardTransactionResponse;

public record CreateOutcome(CardTransactionResponse transaction, Boolean replayed) {}
