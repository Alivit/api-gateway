package com.minispring.apigateway.client;

import com.minispring.apigateway.dto.RegisterRequestDto;
import com.minispring.apigateway.dto.RegisterResponseDto;
import com.minispring.apigateway.dto.UserPIIRequestDto;
import com.minispring.apigateway.mapper.GatewayMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class GatewayOrchestrator {

    private final AuthServiceClient authServiceClient;
    private final UserServiceClient userServiceClient;
    private final GatewayMapper gatewayMapper;

    public Mono<RegisterResponseDto> registerUser(RegisterRequestDto request) {
        log.info("Starting registration for login: {}", request.login());
        return authServiceClient.registerCredentials(gatewayMapper.toAuthRegisterRequest(request))
                .flatMap(userId -> {
                    UserPIIRequestDto piiRequest = gatewayMapper.toUserPIIRequest(request, userId);
                    return userServiceClient.createUserProfile(piiRequest)
                            .map(userPii -> gatewayMapper.toRegisterResponse(userPii, request.login()))
                            .onErrorResume(error -> {
                                log.error("User Service pipeline failed to save profile state for userId {}.", userId);
                                return executeReactiveRollback(userId)
                                        .then(Mono.error(error));
                            });
                });
    }

    private Mono<Void> executeReactiveRollback(UUID userId) {
        return authServiceClient.rollbackAuthUser(userId)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .doBeforeRetry(_ -> log.warn("Compensating rollback failed for userId: {}.", userId))
                )
                .doOnSuccess(_ -> log.info("Compensating transaction successful with ID : {}", userId))
                .doOnError(_ -> log.error("Failed to clear security credentials for userId: {}", userId))
                .then();
    }
}
