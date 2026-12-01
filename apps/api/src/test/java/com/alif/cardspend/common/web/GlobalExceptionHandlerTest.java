package com.alif.cardspend.common.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alif.cardspend.common.exception.BadRequestException;
import com.alif.cardspend.common.exception.ConflictException;
import com.alif.cardspend.common.exception.InvalidStateException;
import com.alif.cardspend.common.exception.NotFoundException;
import com.alif.cardspend.common.exception.UnprocessableException;
import com.alif.cardspend.common.exception.UpstreamTimeoutException;
import com.alif.cardspend.common.exception.UpstreamUnavailableException;
import com.alif.cardspend.support.SignedInWebMvc;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@WebMvcTest(GlobalExceptionHandlerTest.ThrowingController.class)
@Import({ GlobalExceptionHandlerTest.ThrowingController.class, SignedInWebMvc.class })
class GlobalExceptionHandlerTest {

    private static final String SECRET = "jdbc:sqlserver://db;password=hunter2";

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest(name = "{0} -> {1} {2}")
    @CsvSource({
            "not-found,        404, NOT_FOUND",
            "conflict,         409, DUPLICATE_MERCHANT",
            "invalid-state,    409, INVALID_STATE",
            "bad-request,      400, INVALID_SORT",
            "optimistic-lock,  409, CONCURRENT_MODIFICATION",
            "unprocessable,    422, RATE_NOT_AVAILABLE",
            "upstream-down,    502, UPSTREAM_UNAVAILABLE",
            "upstream-timeout, 504, UPSTREAM_TIMEOUT",
            "unexpected,       500, INTERNAL_ERROR"
    })
    void mapsEachExceptionToItsStatusAndCode(String kind, int status, String code) throws Exception {
        mockMvc.perform(get("/test/throw/{kind}", kind).header("X-Correlation-Id", "err-1"))
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.path").value("/test/throw/" + kind))
                .andExpect(jsonPath("$.correlationId").value("err-1"));
    }

    @Test
    void unexpectedErrorDoesNotLeakInternalDetails() throws Exception {
        mockMvc.perform(get("/test/throw/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Unexpected error"))
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    @Test
    void upstreamErrorsDoNotLeakTheCause() throws Exception {
        mockMvc.perform(get("/test/throw/upstream-timeout"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    @Test
    void invalidUuidInPathIs400() throws Exception {
        mockMvc.perform(get("/test/items/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"));
    }

    @Test
    void invalidQueryParameterNamesTheParameter() throws Exception {
        mockMvc.perform(get("/test/numbers").param("n", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("n"));
    }

    @Test
    void invalidHeaderIsReportedByHeaderName() throws Exception {
        mockMvc.perform(get("/test/headers").header("X-Test-Key", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("X-Test-Key"));
    }

    @Test
    void wrongHttpMethodKeepsSpringsStatus() throws Exception {
        // Spring's own exceptions (ErrorResponse) keep their status instead of becoming a 500.
        mockMvc.perform(delete("/test/items/{id}", UUID.randomUUID()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void unknownRouteIs404() throws Exception {
        mockMvc.perform(get("/test/nothing-here"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    // Exists only in this test, so every handler can be reached through real HTTP handling.
    @RestController
    @RequestMapping("/test")
    static class ThrowingController {

        @GetMapping("/throw/{kind}")
        void throwException(@PathVariable String kind) throws Exception {
            throw switch (kind) {
                case "not-found" -> new NotFoundException("Merchant", UUID.randomUUID());
                case "conflict" -> new ConflictException("DUPLICATE_MERCHANT", "Already saved");
                case "invalid-state" -> new InvalidStateException("Already reversed");
                case "bad-request" -> new BadRequestException("INVALID_SORT", "Cannot sort by 'x'");
                case "optimistic-lock" -> new OptimisticLockingFailureException("Row was updated");
                case "unprocessable" -> new UnprocessableException("RATE_NOT_AVAILABLE", "No rate");
                case "upstream-down" -> new UpstreamUnavailableException("Exchange rate provider",
                        new IllegalStateException(SECRET));
                case "upstream-timeout" -> new UpstreamTimeoutException("Exchange rate provider",
                        new TimeoutException(SECRET));
                default -> new IllegalStateException(SECRET);
            };
        }

        @GetMapping("/items/{id}")
        String item(@PathVariable UUID id) {
            return id.toString();
        }

        @GetMapping("/numbers")
        int number(@RequestParam @Min(1) int n) {
            return n;
        }

        @GetMapping("/headers")
        String header(@RequestHeader("X-Test-Key") @NotBlank String key) {
            return key;
        }
    }
}
