package dev.portfolio.gw.service;

import dev.portfolio.gw.domain.WebhookDeliveryEntity;
import dev.portfolio.gw.repo.WebhookDeliveryRepo;
import dev.portfolio.gw.util.HmacSigner;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookDeliveryRepo repo;
    private final MerchantService merchantService;
    private final RestClient restClient = RestClient.create();

    @Value("${gateway.webhook.backoff}")
    private String backoffCsv;

    private int[] backoffSteps() {
        String[] parts = backoffCsv.split(",");
        int[] steps = new int[parts.length];
        for (int i = 0; i < parts.length; i++) steps[i] = Integer.parseInt(parts[i].trim());
        return steps;
    }

    public void enqueue(String merchantId, String eventType, String payload, String targetUrl) {
        String secret = merchantService.webhookSecretFor(merchantId);
        String sig = HmacSigner.signSha256(secret, payload);
        WebhookDeliveryEntity w = WebhookDeliveryEntity.builder()
                .merchantId(merchantId)
                .eventType(eventType)
                .payload(payload)
                .targetUrl(targetUrl)
                .attempt(0)
                .status("PENDING")
                .nextAttemptAt(Instant.now())
                .signature(sig)
                .build();
        repo.save(w);
    }

    @Scheduled(fixedDelay = 5000)
    public void deliverPending() {
        List<WebhookDeliveryEntity> todos =
                repo.findByStatusAndNextAttemptAtBefore("PENDING", Instant.now());
        for (WebhookDeliveryEntity w : todos) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("X-GW-Signature", w.getSignature());
                ResponseEntity<String> resp = restClient.post()
                        .uri(w.getTargetUrl())
                        .headers(h -> h.addAll(headers))
                        .body(w.getPayload())
                        .retrieve()
                        .toEntity(String.class);
                if (resp.getStatusCode().is2xxSuccessful()) {
                    w.setStatus("SENT");
                    w.setLastError(null);
                } else {
                    scheduleRetry(w, "HTTP " + resp.getStatusCode());
                }
            } catch (Exception ex) {
                scheduleRetry(w, ex.getMessage());
            }
            repo.save(w);
        }
    }

    private void scheduleRetry(WebhookDeliveryEntity w, String error) {
        int[] steps = backoffSteps();
        int attempt = w.getAttempt() + 1;
        w.setAttempt(attempt);
        w.setLastError(error);
        if (attempt >= steps.length) {
            w.setStatus("FAILED");
            w.setNextAttemptAt(null);
        } else {
            w.setStatus("PENDING");
            w.setNextAttemptAt(Instant.now().plusSeconds(steps[attempt]));
        }
    }
}
