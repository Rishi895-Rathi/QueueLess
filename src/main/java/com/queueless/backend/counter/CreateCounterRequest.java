package com.queueless.backend.counter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCounterRequest(@NotBlank @Size(max = 50) String name) {
}