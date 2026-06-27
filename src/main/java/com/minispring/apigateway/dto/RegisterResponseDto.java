package com.minispring.apigateway.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RegisterResponseDto(
        UUID userId,
        String login,
        String email,
        String name,
        String surname,
        LocalDate birthDate,
        Boolean active,
        List<Object> cards,
        Instant createdAt,
        Instant updatedAt
) {
}
