package com.queueless.backend.token;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicTokenController {

    private final TokenService tokenService;
    private final LiveQueueService liveQueueService;

    @PostMapping("/queues/{queueId}/tokens")
    @ResponseStatus(HttpStatus.CREATED)
    public JoinQueueResponse join(@PathVariable UUID queueId,
                                  @Valid @RequestBody JoinQueueRequest request) {
        return tokenService.join(queueId, request);
    }

    @GetMapping("/tokens/{tokenId}")
    public TokenStatusResponse getStatus(@PathVariable UUID tokenId,
                                         @RequestHeader("X-Token-Key") String accessKey) {
        return tokenService.getStatus(tokenId, accessKey);
    }

    @PostMapping("/tokens/{tokenId}/cancel")
    public TokenStatusResponse cancel(@PathVariable UUID tokenId,
                                      @RequestHeader("X-Token-Key") String accessKey) {
        return tokenService.cancel(tokenId, accessKey);
    }

    @GetMapping("/queues/{queueId}/live")
    public QueueSnapshotResponse getLive(@PathVariable UUID queueId) {
        return liveQueueService.getSnapshot(queueId);
    }
}