package com.queueless.backend.business;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BusinessRepository extends JpaRepository<Business, UUID> {

    List<Business> findAllByOrderByNameAsc();

    long countByStatus(BusinessStatus status);
}