package com.lawyus.elk.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * 生成/透传全局请求ID。WebFlux 为响应式模型、线程不固定，ThreadLocal（MDC）
 * 的写入与清理可能发生在不同线程上，会污染事件循环线程，因此不使用 MDC，
 * 改为在日志消息中内联 requestId（下游服务的 MDC 结构化字段不受影响）。
 */
@Component
public class RequestIdWebFilter implements WebFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestIdWebFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String incomingRequestId = exchange.getRequest().getHeaders().getFirst("X-Request-ID");
        String requestId = (incomingRequestId != null && !incomingRequestId.isEmpty())
                ? incomingRequestId
                : UUID.randomUUID().toString();

        // 生成/透传全局请求ID，并转发给下游服务
        ServerHttpRequest request = exchange.getRequest().mutate()
                .header("X-Request-ID", requestId)
                .build();

        long startTime = System.currentTimeMillis();
        String uri = request.getURI().getPath();
        String method = request.getMethod().name();
        logger.info("Gateway request started: {} {} with request ID: {}", method, uri, requestId);

        return chain.filter(exchange.mutate().request(request).build())
                .doFinally(signal -> {
                    long duration = System.currentTimeMillis() - startTime;
                    logger.info("Gateway request completed: {} {} with request ID: {} in {} ms",
                            method, uri, requestId, duration);
                });
    }
}
