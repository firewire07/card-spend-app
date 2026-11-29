package com.alif.cardspend.fx.frankfurter;

import java.math.BigDecimal;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.LocalDate;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.alif.cardspend.common.exception.UnprocessableException;
import com.alif.cardspend.common.exception.UpstreamTimeoutException;
import com.alif.cardspend.common.exception.UpstreamUnavailableException;
import com.alif.cardspend.fx.ExchangeRate;
import com.alif.cardspend.fx.ExchangeRateProvider;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FrankfurterExchangeRateClient implements ExchangeRateProvider {

    private static final String UPSTREAM = "Exchange rate provider";

    private final RestClient frankfurterRestClient;

    @Override
    @Cacheable("fx-rates")
    @Retryable(includes = UpstreamUnavailableException.class, maxRetries = 2, delay = 200, multiplier = 2,
            jitter = 50, maxDelay = 1000)
    public ExchangeRate rate(String from, String to, LocalDate date) {
        FrankfurterRatesResponse body = fetch(from, to, date);
        BigDecimal rate = body == null || body.rates() == null ? null : body.rates().get(to);
        if (rate == null) {
            throw rateNotAvailable(from, to, date);
        }
        return new ExchangeRate(from, to, rate, body.date());
    }

    private FrankfurterRatesResponse fetch(String from, String to, LocalDate date) {
        try {
            return frankfurterRestClient.get()
                    .uri("/{date}?base={from}&symbols={to}", date, from, to)
                    .retrieve()
                    .body(FrankfurterRatesResponse.class);
        } catch (HttpClientErrorException ex) {
            // 4xx: unknown currency or a date outside the published range. Retrying will not help.
            throw rateNotAvailable(from, to, date);
        } catch (HttpServerErrorException ex) {
            throw new UpstreamUnavailableException(UPSTREAM, ex);
        } catch (ResourceAccessException ex) {
            if (ex.getCause() instanceof HttpTimeoutException
                    && !(ex.getCause() instanceof HttpConnectTimeoutException)) {
                throw new UpstreamTimeoutException(UPSTREAM, ex);
            }
            throw new UpstreamUnavailableException(UPSTREAM, ex);
        }
    }

    private static UnprocessableException rateNotAvailable(String from, String to, LocalDate date) {
        return new UnprocessableException("RATE_NOT_AVAILABLE",
                "No " + from + " to " + to + " rate is published for " + date);
    }
}
