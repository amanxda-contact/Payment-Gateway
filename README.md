# Mini Payment Gateway (Portfolio-Grade)

A compact, **runnable** payment gateway built with **Java 21 + Spring Boot 3**.
- **Features:** Orders, Payments (UPI intent simulation), Idempotency (DB-based), HMAC-signed Webhooks, Retry with backoff, Basic Recon placeholder.
- **Defaults:** Uses **H2 in-memory DB** for quick start. Switch to Postgres in `application-prod.yml` when needed.
- **Run:** `./mvnw spring-boot:run` (Mac/Linux) or `mvnw.cmd spring-boot:run` (Windows).

## Quickstart
```bash
# 1) Java 21 required
# 2) Start the app
./mvnw spring-boot:run
# App runs on http://localhost:8080
```

## API (minimal)
- `POST /v1/orders` → Create order `{ amount, currency, merchantId, notes }`
- `GET  /v1/orders/{id}` → Fetch order
- `POST /v1/payments` (Idempotency-Key header required) → `{ orderId, method: "UPI_INTENT", vpa?, merchantWebhookUrl }`
- `GET  /v1/payments/{id}` → Fetch payment
- `POST /v1/refunds` (skeleton) → future work
- Webhooks: Sent to merchant URL with header `X-GW-Signature: sha256(secret, payload)`

## Idempotency
Provide `Idempotency-Key` header on `POST /v1/payments` and `POST /v1/refunds`. The gateway stores the first success response and replays it for the same key+scope.

## Webhooks
- Events emitted: `payment.authorized`, `payment.failed`
- Retries with exponential backoff: 1m, 5m, 15m, 1h, 6h, 24h
- HMAC SHA-256 over raw JSON payload using per-merchant secret (demo uses a constant in `MerchantService` for simplicity).

## Run with Postgres (optional)
- Copy `src/main/resources/application-prod.yml` → set DB env and run with `SPRING_PROFILES_ACTIVE=prod`.
- Example:
```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run
```

## Postman
Import `postman_collection.json`. Use the "Create Order" → "Create Payment" → observe webhook delivery flow.

## Stretch ideas
- Split Auth/Capture for cards, add Refunds flow
- Kafka + outbox pattern for webhooks
- Reconciliation CSV import
- OpenTelemetry traces + Prometheus metrics
