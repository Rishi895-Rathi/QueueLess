package com.queueless.backend.token;

import com.queueless.backend.audit.AuditService;
import com.queueless.backend.business.BusinessStatus;
import com.queueless.backend.queue.QueueStatus;
import com.queueless.backend.queue.ServiceQueue;
import com.queueless.backend.queue.ServiceQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

    static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final QueueTokenRepository tokenRepository;
    private final ServiceQueueRepository queueRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final WaitTimeEstimator waitTimeEstimator;
    private final AuditService auditService;
    private final CounterBalancer counterBalancer;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public JoinQueueResponse join(UUID queueId, JoinQueueRequest request) {
        ServiceQueue queue = queueRepository.findByIdForUpdate(queueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));

        if (queue.getStatus() != QueueStatus.OPEN
                || queue.getBusiness().getStatus() != BusinessStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Queue is not accepting customers");
        }

        if (!queue.getBusiness().isOpenAt(LocalDateTime.now(ZONE))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Business is closed right now");
        }

        LocalDate today = LocalDate.now(ZONE);

        if (tokenRepository.existsByQueueIdAndServiceDateAndCustomerPhoneAndStatusIn(
                queueId, today, request.customerPhone(), List.of(TokenStatus.WAITING, TokenStatus.CALLED))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This phone already has an active token");
        }

        int tokenNumber = tokenRepository.findLastTokenNumber(queueId, today) + 1;
        String accessKey = generateAccessKey();

        QueueToken token = tokenRepository.save(new QueueToken(
                queue, today, tokenNumber, request.customerName().trim(),
                request.customerPhone(), hash(accessKey)
        ));

        token.updateCustomerEmail(request.customerEmail());
        counterBalancer.assign(token);

        long peopleAhead = countPeopleAhead(token);
        eventPublisher.publishEvent(new QueueChangedEvent(queueId));

        return new JoinQueueResponse(token.getId(), tokenNumber, accessKey,
                peopleAhead, waitTimeEstimator.estimateMinutes(queue, today, peopleAhead));
    }

    @Transactional(readOnly = true)
    public TokenStatusResponse getStatus(UUID tokenId, String accessKey) {
        return toStatusResponse(findOwnToken(tokenId, accessKey));
    }

    @Transactional
    public TokenStatusResponse cancel(UUID tokenId, String accessKey) {
        UUID queueId = tokenRepository.findQueueId(tokenId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));

        queueRepository.findByIdForUpdate(queueId);

        QueueToken token = findOwnToken(tokenId, accessKey);

        if (token.getStatus() == TokenStatus.SERVED || token.getStatus() == TokenStatus.CANCELLED
                || token.getStatus() == TokenStatus.EXPIRED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Token is " + token.getStatus());
        }

        token.updateStatus(TokenStatus.CANCELLED);
        auditService.record(token.getQueue().getBusiness().getId(), "TOKEN_CANCELLED", token.getId());
        eventPublisher.publishEvent(new QueueChangedEvent(queueId));

        return toStatusResponse(token);
    }

    private QueueToken findOwnToken(UUID tokenId, String accessKey) {
        return tokenRepository.findById(tokenId)
                .filter(found -> matches(accessKey, found.getAccessKeyHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));
    }

    private TokenStatusResponse toStatusResponse(QueueToken token) {
        long peopleAhead = 0;
        String counterName = null;

        if (token.getStatus() == TokenStatus.WAITING) {
            peopleAhead = countPeopleAhead(token);
        }

        if (token.getCounter() != null
                && (token.getStatus() == TokenStatus.CALLED || token.getStatus() == TokenStatus.WAITING)) {
            counterName = token.getCounter().getName();
        }

        return new TokenStatusResponse(token.getTokenNumber(), token.getQueue().getName(), token.getStatus(),
                peopleAhead,
                waitTimeEstimator.estimateMinutes(token.getQueue(), token.getServiceDate(), peopleAhead),
                counterName);
    }

    private long countPeopleAhead(QueueToken token) {
        if (token.getCounter() != null) {
            return tokenRepository.countByCounterIdAndServiceDateAndStatusAndTokenNumberLessThan(
                    token.getCounter().getId(), token.getServiceDate(), TokenStatus.WAITING,
                    token.getTokenNumber());
        }

        return tokenRepository.countByQueueIdAndServiceDateAndStatusAndTokenNumberLessThan(
                token.getQueue().getId(), token.getServiceDate(), TokenStatus.WAITING, token.getTokenNumber());
    }

    private String generateAccessKey() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean matches(String accessKey, String expectedHash) {
        return MessageDigest.isEqual(
                hash(accessKey).getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8));
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}