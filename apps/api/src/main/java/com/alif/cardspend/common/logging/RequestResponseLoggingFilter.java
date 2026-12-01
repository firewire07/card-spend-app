package com.alif.cardspend.common.logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.alif.cardspend.common.web.ApiPaths;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final int MAX_BODY_BYTES = 4096;
    private static final String REDACTED = "[redacted]";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator") || path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        ContentCachingRequestWrapper cachedRequest = new ContentCachingRequestWrapper(request, MAX_BODY_BYTES);
        ContentCachingResponseWrapper cachedResponse = new ContentCachingResponseWrapper(response);
        long start = System.nanoTime();
        try {
            chain.doFilter(cachedRequest, cachedResponse);
        } finally {
            long tookMs = (System.nanoTime() - start) / 1_000_000;
            boolean hidden = hasSecrets(request);
            log.info("REQUEST {} {} body={}", request.getMethod(), pathWithQuery(request),
                    hidden ? REDACTED : body(cachedRequest.getContentAsByteArray()));
            log.info("RESPONSE {} {} {} in {} ms body={}", cachedResponse.getStatus(), request.getMethod(),
                    request.getRequestURI(), tookMs, hidden ? REDACTED : body(cachedResponse.getContentAsByteArray()));
            // The body was only buffered; this sends it on to the client.
            cachedResponse.copyBodyToResponse();
        }
    }

    // Auth bodies carry passwords and tokens.
    private static boolean hasSecrets(HttpServletRequest request) {
        return request.getRequestURI().startsWith(ApiPaths.AUTH + "/");
    }

    private static String pathWithQuery(HttpServletRequest request) {
        String query = request.getQueryString();
        return query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query;
    }

    private static String body(byte[] content) {
        if (content.length == 0) {
            return "-";
        }
        int length = Math.min(content.length, MAX_BODY_BYTES);
        String text = new String(content, 0, length, StandardCharsets.UTF_8);
        String suffix = content.length > MAX_BODY_BYTES ? "...(truncated)" : "";
        return LogMasker.mask(text) + suffix;
    }
}
