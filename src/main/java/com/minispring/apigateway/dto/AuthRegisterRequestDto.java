package com.minispring.apigateway.dto;

import com.minispring.apigateway.util.PasswordNotContainsLogin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.minispring.apigateway.util.ValidationPattern.LOGIN_PATTERN;
import static com.minispring.apigateway.util.ValidationPattern.PASSWORD_PATTERN;

@PasswordNotContainsLogin
public record AuthRegisterRequestDto(

        @NotBlank
        @Size(min = 2, max = 20, message = "Login must be between 2 and 20 characters long")
        @Pattern(regexp = LOGIN_PATTERN, message = "Login is not valid")
        String login,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 12, max = 64, message = "Password must be between 12 and 64 characters long")
        @Pattern(regexp = PASSWORD_PATTERN, message = "Password is not valid")
        String password
){
}
