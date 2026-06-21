package com.minispring.apigateway.exception.handler;

import com.minispring.apigateway.exception.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityExceptionHandler implements ServerAuthenticationEntryPoint, ServerAccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
        log.warn("Reactive Security Filter: Unauthorized access attempt to URL: {}", exchange.getRequest().getPath());
        return createErrorResponse(exchange, HttpStatus.UNAUTHORIZED, "Invalid, missing or expired access token credentials.");
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException denied) {
        log.warn("Reactive Security Filter: Access denied to URL: {} - insufficient permissions", exchange.getRequest().getPath());
        return createErrorResponse(exchange, HttpStatus.FORBIDDEN, "Access Denied: You do not have permission to execute this operation.");
    }

    private Mono<Void> createErrorResponse(ServerWebExchange exchange, HttpStatus status, String message) {
        return Mono.defer(() -> {
            exchange.getResponse().setStatusCode(status);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

            ErrorResponse errorResponse = ErrorResponse.of(
                    status.value(),
                    status.getReasonPhrase(),
                    message
            );

            try {
                byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);

                DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
                return exchange.getResponse().writeWith(Mono.just(buffer));
            } catch (Exception parseException) {
                log.error("Failed to serialize reactive security gateway error payload", parseException);
                return exchange.getResponse().setComplete();
            }
        });
    }
}
