package com.lawyus.elk.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component
public class RequestLoggingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 生成唯一的请求ID
        String requestId = UUID.randomUUID().toString();
        MDC.put("request_id", requestId);
        MDC.put("user_id", httpRequest.getHeader("X-User-ID") != null ? httpRequest.getHeader("X-User-ID") : "unknown");

        long startTime = System.currentTimeMillis();
        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();

        logger.info("Starting request: {} {} with request ID: {}", method, uri, requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = httpResponse.getStatus();
            
            logger.info("Completed request: {} {} with status: {} in {} ms", method, uri, status, duration);
            
            // 清理MDC
            MDC.clear();
        }
    }
}