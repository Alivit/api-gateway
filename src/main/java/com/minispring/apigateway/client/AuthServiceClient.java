package com.minispring.apigateway.client;

import com.minispring.apigateway.dto.AuthRegisterRequestDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

@Configuration
public class AuthServiceClient {

    @Value("${APP_INTERNAL_SECRET}")
    private String internalSecret;
    private final WebClient webClient;

    public AuthServiceClient(@Value("${app.auth-service-url}") String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    public Mono<UUID> registerCredentials(AuthRegisterRequestDto request) {
        return webClient.post()
                .uri("/api/v1/auth/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    if (response == null || !response.containsKey("userId")) {
                        throw new IllegalStateException("Auth service response is missing userId");
                    }
                    return UUID.fromString((String) response.get("userId"));
                });
    }

    public Mono<Void> rollbackAuthUser(UUID userId) {
        return webClient.delete()
                .uri("/api/v1/auth/" + userId)
                .header("X-Internal-Secret", internalSecret)
                .retrieve()
                .toBodilessEntity()
                .then();
    }
}
