package com.queueless.backend.notification;

import com.queueless.backend.token.QueueToken;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AlertTokenRepository extends Repository<QueueToken, UUID> {

    @Query("select t from QueueToken t where t.queue.id = :queueId and t.serviceDate = :today "
            + "and t.status = com.queueless.backend.token.TokenStatus.WAITING order by t.tokenNumber")
    List<QueueToken> findWaiting(@Param("queueId") UUID queueId, @Param("today") LocalDate today);

    // 1 return hua to is thread ne claim kiya, 0 matlab alert pehle hi ja chuka
    @Modifying
    @Query("update QueueToken t set t.approachingNotifiedAt = :now "
            + "where t.id = :id and t.approachingNotifiedAt is null")
    int claimApproaching(@Param("id") UUID id, @Param("now") Instant now);

    @Modifying
    @Query("update QueueToken t set t.closedNotifiedAt = :now "
            + "where t.id = :id and t.closedNotifiedAt is null")
    int claimClosed(@Param("id") UUID id, @Param("now") Instant now);
}