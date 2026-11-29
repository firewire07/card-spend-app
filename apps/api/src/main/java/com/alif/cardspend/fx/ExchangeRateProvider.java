package com.alif.cardspend.fx;

import java.time.LocalDate;

public interface ExchangeRateProvider {

    ExchangeRate rate(String from, String to, LocalDate date);
}
