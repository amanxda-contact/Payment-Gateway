package dev.portfolio.gw.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MerchantService {
    @Value("${gateway.webhook.secret}")
    private String defaultSecret;

    // In real systems this is per-merchant from DB
    public String webhookSecretFor(String merchantId) {
        return defaultSecret;
    }
}
