package com.minispring.apigateway.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record UserPIIResponseDto(
        UUID id,
        String name,
        String surname,
        LocalDate birthDate,
        String email,
        Boolean active,
        List<Object> cards,
        Instant createdAt,
        Instant updatedAt
) {
}
