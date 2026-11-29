package com.alif.cardspend.fx;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRate(String from, String to, BigDecimal rate, LocalDate rateDate) {}
