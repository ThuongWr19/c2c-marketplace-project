package com.marketplace.common.filter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import org.jboss.logging.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Creates or accepts a safe trace ID for every request.
 *
 * The trace ID is: - stored in MDC for logging - returned in response header
 * X-Trace-Id - included in error responses
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_KEY = "traceId";

    private static final Pattern SAFE_TRACE_ID = Pattern.compile("[a-zA-Z0-9-]{1,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String headerTraceId = request.getHeader(TRACE_ID_HEADER);

        String traceId;
        if (headerTraceId != null && SAFE_TRACE_ID.matcher(headerTraceId).matches())
            traceId = headerTraceId;
        else
            traceId = UUID.randomUUID().toString();

        MDC.put(TRACE_ID_KEY, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}
