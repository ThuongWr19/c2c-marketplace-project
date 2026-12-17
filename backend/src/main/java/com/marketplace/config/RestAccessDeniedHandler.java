package com.marketplace.config;

import java.io.IOException;
import java.time.Instant;

import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.marketplace.common.filter.TraceIdFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Returns JSON error when authenticated user does not have permission.
 */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        String traceId = MDC.get(TraceIdFilter.TRACE_ID_KEY);

        if (traceId == null || traceId.isBlank())
            traceId = "unknown";

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader(TraceIdFilter.TRACE_ID_HEADER, traceId);

        String body = """
                    {
                        "code": "FORBIDDEN",
                        "message": "You do not have permission to perform this action",
                        "fieldErrors": [],
                        "traceId": "%s",
                        "timestamp": "%s"
                    }
                """.formatted(traceId, Instant.now().toString());

        response.getWriter().write(body);
    }
}
