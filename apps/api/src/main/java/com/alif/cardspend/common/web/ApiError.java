package com.alif.cardspend.common.web;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import com.alif.cardspend.common.logging.CorrelationId;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
    Instant timestamp,
    int status,
    String error,
    String code,
    String message,
    String path,
    String correlationId,
    List<FieldViolation> violations
) {

    public record FieldViolation(String field, String message) {
    }

    public static ApiError of(
        HttpStatusCode status,
        String code,
        String message,
        String path
    ){
        return of(status, code, message, path, null);
    }

    public static ApiError of(
        HttpStatusCode status,
        String code,
        String message,
        String path,
        List<FieldViolation> violations
    ) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        String reason = resolved != null ? resolved.getReasonPhrase() : String.valueOf(status.value());

        return new ApiError(
            Instant.now(),
            status.value(),
            reason,
            code,
            message,
            path,
            CorrelationId.current(),
            violations
        );
    }
}
