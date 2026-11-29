package com.alif.cardspend.fx.frankfurter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

record FrankfurterRatesResponse(String base, LocalDate date, Map<String, BigDecimal> rates) {}
