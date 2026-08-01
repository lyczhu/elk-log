package com.lawyus.elk.common.filter;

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

        // 生成唯一的请求ID（若网关已透传则沿用，保证端到端可追踪）
        String incomingRequestId = httpRequest.getHeader("X-Request-ID");
        String requestId = (incomingRequestId != null && !incomingRequestId.isEmpty())
                ? incomingRequestId
                : UUID.randomUUID().toString();
        MDC.put("request_id", requestId);
        // X-User-ID 仅接受数字，防伪造/防任意字符串注入日志字段（正式认证体系落地后应从主体获取）
        String userHeader = httpRequest.getHeader("X-User-ID");
        String userId = (userHeader != null && userHeader.matches("\\d+")) ? userHeader : "unknown";
        MDC.put("user_id", userId);

        httpResponse.setHeader("X-Request-ID", requestId);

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
