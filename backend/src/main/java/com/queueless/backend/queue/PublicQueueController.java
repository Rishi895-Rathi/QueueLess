package com.queueless.backend.queue;

import com.queueless.backend.business.Business;
import com.queueless.backend.business.BusinessStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PublicQueueController {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final ServiceQueueRepository queueRepository;

    @GetMapping("/api/public/queues/{queueId}")
    @Transactional(readOnly = true)
    public PublicQueueResponse getQueue(@PathVariable UUID queueId) {
        ServiceQueue queue = queueRepository.findById(queueId)
                .filter(found -> found.getBusiness().getStatus() == BusinessStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));

        Business business = queue.getBusiness();
        boolean accepting = queue.getStatus() == QueueStatus.OPEN
                && business.isOpenAt(LocalDateTime.now(ZONE));

        return new PublicQueueResponse(business.getName(), queue.getName(), queue.getStatus(),
                accepting, business.getOpeningTime(), business.getClosingTime());
    }
}