package com.queueless.backend.notification;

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

@Slf4j
@Component
public class EmailNotifier {

    private final CalledTokenRepository tokenRepository;
    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;

    public EmailNotifier(CalledTokenRepository tokenRepository, JavaMailSender mailSender,
                         @Value("${app.mail.enabled}") boolean enabled,
                         @Value("${spring.mail.username}") String from) {
        this.tokenRepository = tokenRepository;
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
    }

    @Async
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onQueueChanged(QueueChangedEvent event) {
        if (!enabled) {
            return;
        }

        for (QueueToken token : tokenRepository.findPending(event.queueId())) {
            if (tokenRepository.claim(token.getId(), Instant.now()) == 1) {
                send(token);
            }
        }
    }

    private void send(QueueToken token) {
        String place = "the counter";

        if (token.getCounter() != null) {
            place = token.getCounter().getName();
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(token.getCustomerEmail());
        message.setSubject("Your turn has come: token " + token.getTokenNumber());
        message.setText("Token " + token.getTokenNumber() + " is being called. Please go to " + place + ".");

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            log.warn("Email failed for token id {}", token.getId(), exception);
        }
    }
}