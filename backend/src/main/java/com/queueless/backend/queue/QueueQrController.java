package com.queueless.backend.queue;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class QueueQrController {

    private final QrCodeService qrCodeService;

    @GetMapping("/api/queues/{queueId}/qr")
    public ResponseEntity<byte[]> getQrCode(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId) {
        UUID businessId = UUID.fromString(jwt.getClaimAsString("businessId"));

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"queue-qr.png\"")
                .body(qrCodeService.generate(businessId, queueId));
    }
}