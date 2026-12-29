package com.queueless.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^[\\x20-\\x7E]{1,72}$", message = "is not valid") String password
) {
}