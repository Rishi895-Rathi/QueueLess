package com.queueless.backend.notification;

import com.queueless.backend.token.QueueToken;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CalledTokenRepository extends Repository<QueueToken, UUID> {

    @Query("select t from QueueToken t where t.queue.id = :queueId "
            + "and t.status = com.queueless.backend.token.TokenStatus.CALLED "
            + "and t.customerEmail is not null "
            + "and (t.calledNotifiedAt is null or t.calledNotifiedAt < t.calledAt)")
    List<QueueToken> findPending(@Param("queueId") UUID queueId);

    @Modifying
    @Query("update QueueToken t set t.calledNotifiedAt = :now where t.id = :id "
            + "and (t.calledNotifiedAt is null or t.calledNotifiedAt < t.calledAt)")
    int claim(@Param("id") UUID id, @Param("now") Instant now);
}
