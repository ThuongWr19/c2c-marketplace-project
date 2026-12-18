package com.marketplace.config;

import java.io.IOException;
import java.time.Instant;

import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.marketplace.common.filter.TraceIdFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Returns JSON error when user is not authenticated.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        String traceId = MDC.get(TraceIdFilter.TRACE_ID_KEY);

        if (traceId == null || traceId.isBlank())
            traceId = "unknown";

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader(TraceIdFilter.TRACE_ID_HEADER, traceId);

        String body = """
                {
                    "code": "UNAUTHENTICATED",
                    "message": "Authentication required",
                    "fieldErrors": [],
                    "traceId": "%s",
                    "timestamp": "%s"
                }
                """.formatted(traceId, Instant.now().toString());

        response.getWriter().write(body);
    }
}
