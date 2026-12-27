package com.queueless.backend.analytics;

import com.queueless.backend.token.QueueToken;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AnalyticsRepository extends Repository<QueueToken, UUID> {

    @Query("select t from QueueToken t where t.queue.business.id = :businessId "
            + "and t.serviceDate >= :fromDate")
    List<QueueToken> findSince(@Param("businessId") UUID businessId, @Param("fromDate") LocalDate fromDate);
}