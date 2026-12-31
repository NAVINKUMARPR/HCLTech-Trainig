package com.hcl.assessment9.monitoring.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Assigns and propagates a validated request/correlation identifier in SLF4J MDC
 * and logs sanitized request completion metadata (method, path, status, duration).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String MDC_KEY = "correlationId";

    private static final Pattern SAFE_ID_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String incoming = request.getHeader(CORRELATION_ID_HEADER);
        if (incoming == null || incoming.isBlank()) {
            incoming = request.getHeader(REQUEST_ID_HEADER);
        }

        boolean replacedInvalid = false;
        String correlationId;
        if (incoming != null && SAFE_ID_PATTERN.matcher(incoming.trim()).matches()) {
            correlationId = incoming.trim();
        } else {
            replacedInvalid = incoming != null && !incoming.isBlank();
            correlationId = UUID.randomUUID().toString();
        }

        long startNanos = System.nanoTime();
        MDC.put(MDC_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        if (replacedInvalid) {
            log.warn("Replaced invalid incoming correlation ID header with generated ID");
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            String safePath = LogSanitizer.sanitize(request.getRequestURI());
            String safeMethod = LogSanitizer.sanitize(request.getMethod());
            int status = response.getStatus();

            // Log request outcome without headers, cookies, query secrets, or request bodies
            if (status >= 500) {
                log.error("HTTP request failed method={} path={} status={} durationMs={}",
                        safeMethod, safePath, status, durationMs);
            } else if (status >= 400) {
                log.warn("HTTP request completed with client error method={} path={} status={} durationMs={}",
                        safeMethod, safePath, status, durationMs);
            } else {
                log.info("HTTP request completed method={} path={} status={} durationMs={}",
                        safeMethod, safePath, status, durationMs);
            }

            // Critical: clear MDC to prevent leaking correlationId across pooled threads
            MDC.remove(MDC_KEY);
        }
    }
}
