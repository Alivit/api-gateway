package com.minispring.apigateway.client;

import com.minispring.apigateway.dto.UserPIIRequestDto;
import com.minispring.apigateway.dto.UserPIIResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class UserServiceClient {

    @Value("${APP_INTERNAL_SECRET}")
    private String internalSecret;
    private final WebClient webClient;

    public UserServiceClient(@Value("${app.user-service-url}") String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    public Mono<UserPIIResponseDto> createUserProfile(UserPIIRequestDto request) {
        return webClient.post()
                .uri("/api/v1/users")
                .header("Internal-Secret", internalSecret)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UserPIIResponseDto.class);
    }
}
