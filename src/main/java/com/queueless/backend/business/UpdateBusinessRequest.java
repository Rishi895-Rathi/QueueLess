package com.queueless.backend.business;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;

// can change the operating hours

public record UpdateBusinessRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be 10 to 15 digits") String phone,
        LocalTime openingTime,
        LocalTime closingTime,
        DayOfWeek weeklyOff
) {
}