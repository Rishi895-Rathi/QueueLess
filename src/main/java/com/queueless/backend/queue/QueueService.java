package com.queueless.backend.queue;

import com.queueless.backend.business.Business;
import com.queueless.backend.business.BusinessRepository;
import com.queueless.backend.business.BusinessStatus;
import com.queueless.backend.counter.Counter;
import com.queueless.backend.counter.CounterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final ServiceQueueRepository queueRepository;
    private final BusinessRepository businessRepository;
    private final CounterRepository counterRepository;

    @Transactional
    public QueueResponse createQueue(UUID businessId, CreateQueueRequest request) {
        Business business = findActiveBusiness(businessId);
        String name = request.name().trim();

        if (queueRepository.existsByBusinessIdAndNameIgnoreCase(businessId, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Queue name already exists");
        }

        ServiceQueue queue = queueRepository.save(
                new ServiceQueue(business, name, request.averageServiceMinutes())
        );
        counterRepository.save(new Counter(queue, "Counter 1"));

        return toResponse(queue);
    }

    @Transactional(readOnly = true)
    public List<QueueResponse> getQueues(UUID businessId) {
        findActiveBusiness(businessId);

        return queueRepository.findByBusinessIdOrderByNameAsc(businessId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Business findActiveBusiness(UUID businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        if (business.getStatus() == BusinessStatus.INACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Business is inactive");
        }

        return business;
    }

    private QueueResponse toResponse(ServiceQueue queue) {
        return new QueueResponse(
                queue.getId(),
                queue.getName(),
                queue.getAverageServiceMinutes(),
                queue.getStatus()
        );
    }
}