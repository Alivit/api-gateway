package com.minispring.apigateway.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

import static com.minispring.apigateway.util.ValidationPattern.NAME_PATTERN;

public record UserPIIRequestDto(

        @NotNull
        UUID id,

        @NotBlank
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters long")
        @Pattern(regexp = NAME_PATTERN, message = "Name is not valid")
        String name,

        @NotBlank
        @Size(min = 2, max = 100, message = "Surname must be between 2 and 100 characters long")
        @Pattern(regexp = NAME_PATTERN, message = "Surname is not valid")
        String surname,

        @Past(message = "The date of birth must be in the past")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate birthDate,

        @Email
        @NotBlank
        String email
) {
}
