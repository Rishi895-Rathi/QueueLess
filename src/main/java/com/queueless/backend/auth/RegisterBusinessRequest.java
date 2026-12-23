package com.queueless.backend.auth;

import com.queueless.backend.business.BusinessCategory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterBusinessRequest(
        @NotBlank @Size(max = 150) String businessName,
        @NotNull BusinessCategory category,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be 10 to 15 digits") String phone,
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Pattern(regexp = "^[\\x20-\\x7E]{8,72}$", message = "must be 8 to 72 characters") String password
) {
}