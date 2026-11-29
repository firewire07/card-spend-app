package com.alif.cardspend.common.logging;

import java.io.IOException;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OutboundLoggingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        String correlationId = CorrelationId.current();
        if (correlationId != null) {
            request.getHeaders().set(CorrelationId.HEADER, correlationId);
        }

        long start = System.nanoTime();
        try {
            ClientHttpResponse response = execution.execute(request, body);
            log.info("OUTBOUND {} {} -> {} in {} ms", request.getMethod(), request.getURI(),
                    response.getStatusCode().value(), elapsedMs(start));
            return response;
        } catch (IOException ex) {
            log.warn("OUTBOUND {} {} -> failed in {} ms: {}", request.getMethod(), request.getURI(),
                    elapsedMs(start), ex.toString());
            throw ex;
        }
    }

    private static long elapsedMs(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }
}
