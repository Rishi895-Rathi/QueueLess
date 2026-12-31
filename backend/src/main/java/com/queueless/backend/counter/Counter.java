package com.queueless.backend.counter;

import com.queueless.backend.queue.ServiceQueue;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.util.UUID;

@Entity
@Table(name = "counters")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Counter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "queue_id", nullable = false)
    private ServiceQueue queue;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private boolean paused;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Counter(ServiceQueue queue, String name) {
        this.queue = queue;
        this.name = name;
        this.active = true;
    }

    void updateActive(boolean active) {
        this.active = active;
    }

    void updatePaused(boolean paused) {
        this.paused = paused;
    }

    public boolean isAvailable() {
        return active && !paused;
    }
}