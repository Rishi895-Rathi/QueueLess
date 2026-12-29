package com.queueless.backend.token;

import com.queueless.backend.queue.ServiceQueue;
import com.queueless.backend.queue.ServiceQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LiveQueueService {

    private final QueueTokenRepository tokenRepository;
    private final ServiceQueueRepository queueRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public QueueSnapshotResponse getSnapshot(UUID queueId) {
        ServiceQueue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));

        LocalDate today = LocalDate.now(TokenService.ZONE);

        List<Integer> calledTokens = tokenRepository
                .findByQueueIdAndServiceDateAndStatusInOrderByTokenNumberAsc(
                        queueId, today, List.of(TokenStatus.CALLED))
                .stream()
                .map(QueueToken::getTokenNumber)
                .toList();

        long waitingCount = tokenRepository.countByQueueIdAndServiceDateAndStatus(
                queueId, today, TokenStatus.WAITING);

        return new QueueSnapshotResponse(queueId, queue.getStatus(), calledTokens, waitingCount);
    }
}