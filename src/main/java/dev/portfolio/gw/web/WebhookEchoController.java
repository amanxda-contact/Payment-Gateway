package dev.portfolio.gw.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/_tools/echo-webhook")
public class WebhookEchoController {
    // Use this as merchantWebhookUrl for local testing: http://localhost:8080/_tools/echo-webhook
    @PostMapping
    public ResponseEntity<String> accept(@RequestBody String body, @RequestHeader(value = "X-GW-Signature", required = false) String sig) {
        System.out.println("Webhook received. Signature=" + sig + " Payload=" + body);
        return ResponseEntity.ok("ok");
    }
}
