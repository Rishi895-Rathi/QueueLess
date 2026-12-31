package com.queueless.backend.notification;

import com.queueless.backend.token.QueueChangedEvent;
import com.queueless.backend.token.QueueToken;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class EmailNotifier {

    private final CalledTokenRepository tokenRepository;
    private final BusinessMailer mailer;

    @Value("${app.mail.enabled}")
    private boolean enabled;

    @Async
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onQueueChanged(QueueChangedEvent event) {
        if (!enabled) {
            return;
        }

        for (QueueToken token : tokenRepository.findPending(event.queueId())) {
            if (tokenRepository.claim(token.getId(), Instant.now()) == 1) {
                String place = "the counter";

                if (token.getCounter() != null) {
                    place = token.getCounter().getName();
                }

                mailer.send(token, "Your turn has come", "Please go to " + place + ".");
            }
        }
    }
}