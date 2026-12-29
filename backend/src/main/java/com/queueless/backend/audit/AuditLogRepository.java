package com.queueless.backend.audit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    @Query("select new com.queueless.backend.audit.AuditLogResponse"
            + "(a.action, a.entityId, u.fullName, a.createdAt) "
            + "from AuditLog a left join User u on u.id = a.actorId "
            + "where a.businessId = :businessId order by a.createdAt desc")
    List<AuditLogResponse> findRecent(@Param("businessId") UUID businessId, Pageable pageable);
}