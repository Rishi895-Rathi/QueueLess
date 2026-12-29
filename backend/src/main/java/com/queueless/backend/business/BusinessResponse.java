package com.queueless.backend.business;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

// idher se timing leta hai business ki opening or clsoing ki or deatils ko aage dene mein help krta hai
public record BusinessResponse(UUID id, String name, BusinessCategory category, String phone,
                               BusinessStatus status, LocalTime openingTime,
                               LocalTime closingTime, DayOfWeek weeklyOff) {
}