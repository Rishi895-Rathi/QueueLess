package com.queueless.backend.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "businesses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BusinessCategory category;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BusinessStatus status;

    // Null ho to business hamesha khula maana jaata hai
    private LocalTime openingTime;

    private LocalTime closingTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private DayOfWeek weeklyOff;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Business(String name, BusinessCategory category, String phone) {
        this.name = name;
        this.category = category;
        this.phone = phone;
        this.status = BusinessStatus.ACTIVE;
    }

    // Sirf Super Admin ke activate/deactivate ke liye
    public void updateStatus(BusinessStatus status) {
        this.status = status;
    }

    // Business owner apni profile aur timings update karta hai
    public void updateProfile(String name, String phone, LocalTime openingTime,
                              LocalTime closingTime, DayOfWeek weeklyOff) {
        this.name = name;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.weeklyOff = weeklyOff;
    }

    // Weekly off ya timing ke bahar ho to false, closing time khud shamil nahi
    public boolean isOpenAt(LocalDateTime dateTime) {
        if (dateTime.getDayOfWeek() == weeklyOff) {
            return false;
        }

        if (openingTime == null || closingTime == null) {
            return true;
        }

        LocalTime time = dateTime.toLocalTime();
        return !time.isBefore(openingTime) && time.isBefore(closingTime);
    }
}