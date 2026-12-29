package com.queueless.backend.token;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class QueueUpdatePublisher {

    private final LiveQueueService liveQueueService;
    private final SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(QueueChangedEvent event) {
        messagingTemplate.convertAndSend(
                "/topic/queues/" + event.queueId(),
                liveQueueService.getSnapshot(event.queueId()));
    }
}