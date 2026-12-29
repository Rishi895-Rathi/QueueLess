package com.queueless.backend.notification;

import com.queueless.backend.token.QueueChangedEvent;
import com.queueless.backend.token.QueueToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/*
 * SMS abhi band hai. Chalu karne ke steps:
 * 1. Business ke naam se DLT portal par registration karo (entity aur sender ID).
 * 2. SMS template approve karwao, jaise: "Your token {#var#} is being called. - BUSINESS"
 * 3. MSG91 account banao, balance daalo, aur wahi template wahan add karo.
 *    Template ke variable ka naam "token" rakho.
 * 4. .env mein daalo: SMS_ENABLED=true, MSG91_AUTH_KEY, MSG91_TEMPLATE_ID
 * 5. App restart karke apne number par test karo. Delivery MSG91 dashboard mein check karo.
 * 6. Customer ko join page par batao ki is number par SMS aayega.
 */
@Slf4j
@Component
public class SmsNotifier {

    private final CalledSmsRepository tokenRepository;
    private final RestClient restClient;
    private final boolean enabled;
    private final String authKey;
    private final String templateId;

    public SmsNotifier(CalledSmsRepository tokenRepository,
                       @Value("${app.sms.enabled}") boolean enabled,
                       @Value("${app.sms.auth-key}") String authKey,
                       @Value("${app.sms.template-id}") String templateId) {
        this.tokenRepository = tokenRepository;
        this.enabled = enabled;
        this.authKey = authKey;
        this.templateId = templateId;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Async
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onQueueChanged(QueueChangedEvent event) {
        if (!enabled) {
            return;
        }

        Instant since = Instant.now().minus(Duration.ofMinutes(10));

        for (QueueToken token : tokenRepository.findPending(event.queueId(), since)) {
            if (tokenRepository.claim(token.getId(), Instant.now()) == 1) {
                send(token);
            }
        }
    }

    private void send(QueueToken token) {
        Map<String, Object> request = Map.of(
                "template_id", templateId,
                "recipients", List.of(Map.of(
                        "mobiles", "91" + token.getCustomerPhone(),
                        "token", String.valueOf(token.getTokenNumber()))));

        try {
            String response = restClient.post()
                    .uri("https://control.msg91.com/api/v5/flow")
                    .header("authkey", authKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);

            log.info("SMS response for token id {}: {}", token.getId(), response);
        } catch (RestClientException exception) {
            log.warn("SMS failed for token id {}", token.getId(), exception);
        }
    }
}