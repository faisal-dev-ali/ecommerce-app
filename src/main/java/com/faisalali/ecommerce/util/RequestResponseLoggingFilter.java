package com.faisalali.ecommerce.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@WebFilter("/*")
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);

    // 🔹 Swagger & other endpoints to skip logging
    private static final List<String> EXCLUDE_PATHS = List.of(
            "/swagger", "/v3/api-docs", "/swagger-ui", "/swagger-resources", "/webjars", "/actuator", "/health"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().toLowerCase();

        return path.contains("swagger")
                || path.contains("api-docs")
                || path.contains("swagger-ui")
                || path.contains("swagger-config")
                || path.contains("webjars")
                || path.contains("actuator")
                || path.contains("health");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        Instant start = Instant.now();

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            Instant end = Instant.now();
            logRequestResponse(requestWrapper, responseWrapper, Duration.between(start, end).toMillis());
            responseWrapper.copyBodyToResponse();
        }
    }

    private void logRequestResponse(ContentCachingRequestWrapper request,
                                    ContentCachingResponseWrapper response,
                                    long timeTaken) {

        String uri = request.getRequestURI();
        String method = request.getMethod();

        // Limit body size in logs to avoid huge payloads
        String requestBody = getPayload(request.getContentAsByteArray());
        String responseBody = getPayload(response.getContentAsByteArray());

        LOGGER.info("""
                Method       : {}
                URI          : {}
                Status       : {}
                Duration     : {} ms
                RequestBody  : {}
                ResponseBody : {}
                """,
                method, uri, response.getStatus(), timeTaken, requestBody, responseBody);
    }

    private String getPayload(byte[] buf) {
        if (buf == null || buf.length == 0) {
            return "[empty]";
        }
        try {
            return new String(buf, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "[unreadable payload]";
        }
    }
}