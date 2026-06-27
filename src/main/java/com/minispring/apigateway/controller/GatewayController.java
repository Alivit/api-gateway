package com.minispring.apigateway.controller;

import com.minispring.apigateway.client.GatewayOrchestrator;
import com.minispring.apigateway.dto.RegisterRequestDto;
import com.minispring.apigateway.dto.RegisterResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayOrchestrator orchestrator;

    @PostMapping("/registration")
    public Mono<ResponseEntity<RegisterResponseDto>> register(@RequestBody @Valid RegisterRequestDto request) {
        return orchestrator.registerUser(request)
                .map(response -> {
                    URI location = UriComponentsBuilder
                            .fromUriString("/api/v1/users")
                            .path("/{id}")
                            .buildAndExpand(response.userId())
                            .toUri();
                    return ResponseEntity.created(location).body(response);
                });
    }
}
