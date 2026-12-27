package com.queueless.backend.token;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenExpiryJob {

    private final TokenExpiryRepository expiryRepository;

    // Startup par bhi chalta hai, kyunki raat ko server band raha ho to job miss ho sakti hai
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void expireOldTokens() {
        int count = expiryRepository.expireBefore(
                LocalDate.now(TokenService.ZONE),
                List.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.SKIPPED),
                TokenStatus.EXPIRED);

        log.info("Expired {} old tokens", count);
    }
}