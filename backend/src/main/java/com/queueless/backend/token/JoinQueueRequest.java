package com.queueless.backend.token;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record JoinQueueRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "must be 10 digits") String customerPhone,
        @Email @Size(max = 150) String customerEmail
) {
}