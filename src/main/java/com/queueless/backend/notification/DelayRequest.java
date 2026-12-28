package com.queueless.backend.notification;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DelayRequest(@NotNull @Min(1) @Max(240) Integer minutes) {
}