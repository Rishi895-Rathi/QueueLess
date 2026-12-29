package com.queueless.backend.token;

import com.queueless.backend.queue.ServiceQueue;
import com.queueless.backend.counter.Counter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "queue_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QueueToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "queue_id", nullable = false)
    private ServiceQueue queue;

    @Column(nullable = false)
    private LocalDate serviceDate;

    @Column(nullable = false)
    private int tokenNumber;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 10)
    private String customerPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TokenStatus status;

    @Column(nullable = false, length = 64)
    private String accessKeyHash;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant calledAt;

    private Instant servedAt;

    private String customerEmail;

    private Instant calledNotifiedAt;

    private Instant smsNotifiedAt;

    // Alert ek hi baar jaaye, isliye bhejne ka time yaad rakhte hain
    private Instant approachingNotifiedAt;

    private Instant closedNotifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counter_id")
    private Counter counter;

    void assignCounter(Counter counter) {
        this.counter = counter;
    }

    void updateCustomerEmail(String customerEmail) {
        if (customerEmail != null && !customerEmail.isBlank()) {
            this.customerEmail = customerEmail.trim();
        }
    }

    public QueueToken(ServiceQueue queue, LocalDate serviceDate, int tokenNumber,
                      String customerName, String customerPhone, String accessKeyHash) {
        this.queue = queue;
        this.serviceDate = serviceDate;
        this.tokenNumber = tokenNumber;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.accessKeyHash = accessKeyHash;
        this.status = TokenStatus.WAITING;
    }

    void updateStatus(TokenStatus status) {
        this.status = status;

        if (status == TokenStatus.CALLED) {
            this.calledAt = Instant.now();
        }

        if (status == TokenStatus.SERVED) {
            this.servedAt = Instant.now();
        }
    }
}