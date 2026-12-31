package com.queueless.backend.token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QueueTokenRepository extends JpaRepository<QueueToken, UUID> {

    @Query("select coalesce(max(t.tokenNumber), 0) from QueueToken t "
            + "where t.queue.id = :queueId and t.serviceDate = :serviceDate")
    int findLastTokenNumber(@Param("queueId") UUID queueId, @Param("serviceDate") LocalDate serviceDate);

    @Query("select t.queue.id from QueueToken t where t.id = :tokenId")
    Optional<UUID> findQueueId(@Param("tokenId") UUID tokenId);

    boolean existsByQueueIdAndServiceDateAndCustomerPhoneAndStatusIn(
            UUID queueId, LocalDate serviceDate, String customerPhone, Collection<TokenStatus> statuses);

    boolean existsByCounterIdAndServiceDateAndStatus(UUID counterId, LocalDate serviceDate, TokenStatus status);

    long countByQueueIdAndServiceDateAndStatusAndTokenNumberLessThan(
            UUID queueId, LocalDate serviceDate, TokenStatus status, int tokenNumber);

    long countByQueueIdAndServiceDateAndStatus(UUID queueId, LocalDate serviceDate, TokenStatus status);

    long countByCounterIdAndServiceDateAndStatus(UUID counterId, LocalDate serviceDate, TokenStatus status);

    long countByCounterIdAndServiceDateAndStatusAndTokenNumberLessThan(
            UUID counterId, LocalDate serviceDate, TokenStatus status, int tokenNumber);

    Optional<QueueToken> findFirstByQueueIdAndServiceDateAndStatusOrderByTokenNumberAsc(
            UUID queueId, LocalDate serviceDate, TokenStatus status);

    Optional<QueueToken> findFirstByCounterIdAndServiceDateAndStatusOrderByTokenNumberAsc(
            UUID counterId, LocalDate serviceDate, TokenStatus status);

    List<QueueToken> findByQueueIdAndServiceDateAndStatusInOrderByTokenNumberAsc(
            UUID queueId, LocalDate serviceDate, Collection<TokenStatus> statuses);

    Optional<QueueToken> findByIdAndQueueIdAndServiceDate(UUID id, UUID queueId, LocalDate serviceDate);

    List<QueueToken> findTop10ByQueueIdAndServiceDateAndStatusAndCalledAtIsNotNullOrderByServedAtDesc(
            UUID queueId, LocalDate serviceDate, TokenStatus status);
}