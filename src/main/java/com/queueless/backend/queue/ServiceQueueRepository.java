package com.queueless.backend.queue;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceQueueRepository extends JpaRepository<ServiceQueue, UUID> {

    boolean existsByBusinessIdAndNameIgnoreCase(UUID businessId, String name);

    List<ServiceQueue> findByBusinessIdOrderByNameAsc(UUID businessId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from ServiceQueue q where q.id = :id")
    Optional<ServiceQueue> findByIdForUpdate(@Param("id") UUID id);
}