package com.queueless.backend.token;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

public interface TokenExpiryRepository extends Repository<QueueToken, UUID> {

    // Ek hi query mein saare purane tokens update, unhe ek ek karke load nahi karna padta
    @Modifying
    @Query("update QueueToken t set t.status = :expired "
            + "where t.serviceDate < :today and t.status in :statuses")
    int expireBefore(@Param("today") LocalDate today,
                     @Param("statuses") Collection<TokenStatus> statuses,
                     @Param("expired") TokenStatus expired);
}