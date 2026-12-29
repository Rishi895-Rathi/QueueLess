package com.queueless.backend.notification;

import com.queueless.backend.queue.QueueStatus;
import com.queueless.backend.queue.ServiceQueueRepository;
import com.queueless.backend.token.QueueChangedEvent;
import com.queueless.backend.token.QueueToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class AlertNotifier {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final int APPROACHING_LIMIT = 2;

    private final AlertTokenRepository tokenRepository;
    private final ServiceQueueRepository queueRepository;
    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;

    public AlertNotifier(AlertTokenRepository tokenRepository, ServiceQueueRepository queueRepository,
                         JavaMailSender mailSender,
                         @Value("${app.mail.enabled}") boolean enabled,
                         @Value("${spring.mail.username}") String from) {
        this.tokenRepository = tokenRepository;
        this.queueRepository = queueRepository;
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
    }

    // Queue mein koi bhi badlav ho: close hui to sabko batao, warna agle 2 customers ko
    @Async
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onQueueChanged(QueueChangedEvent event) {
        if (!enabled) {
            return;
        }

        boolean closed = queueRepository.findById(event.queueId())
                .filter(queue -> queue.getStatus() == QueueStatus.CLOSED)
                .isPresent();

        List<QueueToken> waiting = waitingTokens(event.queueId());

        if (closed) {
            for (QueueToken token : waiting) {
                if (token.getCustomerEmail() != null
                        && tokenRepository.claimClosed(token.getId(), Instant.now()) == 1) {
                    send(token, "Queue closed for new entries",
                            "The queue is closed for new customers. Your token is still valid.");
                }
            }
            return;
        }

        for (QueueToken token : waiting.stream().limit(APPROACHING_LIMIT).toList()) {
            if (token.getCustomerEmail() != null
                    && tokenRepository.claimApproaching(token.getId(), Instant.now()) == 1) {
                send(token, "Your turn is near", "Please reach the business soon. Your turn is near.");
            }
        }
    }

    // Delay staff khud bhejta hai, isliye har baar sab waiting customers ko jaata hai
    @Async
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public void onQueueDelayed(QueueDelayedEvent event) {
        if (!enabled) {
            return;
        }

        for (QueueToken token : waitingTokens(event.queueId())) {
            if (token.getCustomerEmail() != null) {
                send(token, "Queue is delayed",
                        "The queue is running late by about " + event.minutes() + " minutes.");
            }
        }
    }

    private List<QueueToken> waitingTokens(UUID queueId) {
        return tokenRepository.findWaiting(queueId, LocalDate.now(ZONE));
    }

    private void send(QueueToken token, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(token.getCustomerEmail());
        message.setSubject(subject + ": token " + token.getTokenNumber());
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            log.warn("Alert email failed for token id {}", token.getId(), exception);
        }
    }
}