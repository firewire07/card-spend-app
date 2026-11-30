package com.alif.cardspend.fx.frankfurter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.alif.cardspend.common.exception.UnprocessableException;
import com.alif.cardspend.common.exception.UpstreamTimeoutException;
import com.alif.cardspend.common.exception.UpstreamUnavailableException;
import com.alif.cardspend.common.logging.CorrelationId;
import com.alif.cardspend.common.logging.LoggingConfig;
import com.alif.cardspend.fx.ExchangeRate;
import com.alif.cardspend.fx.ExchangeRateProvider;
import com.alif.cardspend.fx.config.FxConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

// A real local HTTP server instead of MockRestServiceServer: the mock replaces the HTTP client,
// so the timeouts, retries and caching we configured would not be tested.
@RestClientTest(FrankfurterExchangeRateClient.class)
@Import({ FxConfig.class, LoggingConfig.class })
@ImportAutoConfiguration(CacheAutoConfiguration.class)
class FrankfurterExchangeRateClientTest {

    private static final LocalDate DATE = LocalDate.parse("2026-11-03");
    private static final String MYR_RATE = """
            {"base":"USD","date":"2026-11-03","rates":{"MYR":4.077}}
            """;

    private static final AtomicInteger CALLS = new AtomicInteger();
    private static final CopyOnWriteArrayList<HttpExchange> REQUESTS = new CopyOnWriteArrayList<>();
    private static volatile Responder responder;
    private static final HttpServer SERVER = startServer();

    // The interface, not the class: Spring wraps the client in a proxy that adds caching and retry.
    @Autowired
    private ExchangeRateProvider client;
    @Autowired
    private CacheManager cacheManager;

    @DynamicPropertySource
    static void fxProperties(DynamicPropertyRegistry registry) {
        registry.add("fx.base-url", () -> "http://localhost:" + SERVER.getAddress().getPort() + "/v1");
        registry.add("fx.read-timeout", () -> "300ms");
    }

    @BeforeEach
    void reset() {
        CALLS.set(0);
        REQUESTS.clear();
        cacheManager.getCache("fx-rates").clear();
    }

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @Test
    void returnsTheRateAndForwardsTheCorrelationId() {
        responder = exchange -> reply(exchange, 200, MYR_RATE);
        MDC.put(CorrelationId.MDC_KEY, "test-fx-1");

        ExchangeRate rate = client.rate("USD", "MYR", DATE);

        assertThat(rate.rate()).isEqualByComparingTo("4.077");
        assertThat(rate.rateDate()).isEqualTo(DATE);
        HttpExchange request = REQUESTS.getFirst();
        assertThat(request.getRequestURI()).hasToString("/v1/2026-11-03?base=USD&symbols=MYR");
        assertThat(request.getRequestHeaders().getFirst(CorrelationId.HEADER)).isEqualTo("test-fx-1");
    }

    @Test
    void keepsThePublishedDateForWeekends() {
        // Frankfurter answers a Saturday with Friday's rate.
        responder = exchange -> reply(exchange, 200, """
                {"base":"USD","date":"2026-11-06","rates":{"MYR":4.08}}
                """);

        ExchangeRate rate = client.rate("USD", "MYR", LocalDate.parse("2026-11-07"));

        assertThat(rate.rateDate()).isEqualTo(LocalDate.parse("2026-11-06"));
    }

    @Test
    void secondCallForTheSameRateIsServedFromCache() {
        responder = exchange -> reply(exchange, 200, MYR_RATE);

        client.rate("USD", "MYR", DATE);
        client.rate("USD", "MYR", DATE);

        assertThat(CALLS).hasValue(1);
    }

    @Test
    void clientErrorIsUnprocessableAndNotRetried() {
        responder = exchange -> reply(exchange, 404, "{\"message\":\"not found\"}");

        assertThatThrownBy(() -> client.rate("USD", "MYR", DATE))
                .isInstanceOf(UnprocessableException.class)
                .hasFieldOrPropertyWithValue("code", "RATE_NOT_AVAILABLE");
        assertThat(CALLS).hasValue(1);
    }

    @Test
    void serverErrorIsRetriedTwiceThenReported() {
        responder = exchange -> reply(exchange, 503, "");

        assertThatThrownBy(() -> client.rate("USD", "MYR", DATE)).isInstanceOf(UpstreamUnavailableException.class);
        assertThat(CALLS).hasValue(3);
    }

    @Test
    void recoversWhenARetrySucceeds() {
        responder = exchange -> reply(exchange, CALLS.get() == 1 ? 500 : 200, MYR_RATE);

        ExchangeRate rate = client.rate("USD", "MYR", DATE);

        assertThat(rate.rate()).isEqualByComparingTo("4.077");
        assertThat(CALLS).hasValue(2);
    }

    @Test
    void failuresAreNotCached() {
        responder = exchange -> reply(exchange, 503, "");
        assertThatThrownBy(() -> client.rate("USD", "MYR", DATE)).isInstanceOf(UpstreamUnavailableException.class);

        responder = exchange -> reply(exchange, 200, MYR_RATE);

        assertThat(client.rate("USD", "MYR", DATE).rate()).isEqualByComparingTo("4.077");
    }

    @Test
    void slowResponseTimesOutWithoutRetry() {
        responder = exchange -> {
            sleep(1_000);
            reply(exchange, 200, MYR_RATE);
        };

        assertThatThrownBy(() -> client.rate("USD", "MYR", DATE)).isInstanceOf(UpstreamTimeoutException.class);
        assertThat(CALLS).hasValue(1);
    }

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                CALLS.incrementAndGet();
                REQUESTS.add(exchange);
                responder.respond(exchange);
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    @FunctionalInterface
    private interface Responder {
        void respond(HttpExchange exchange) throws IOException;
    }
}
