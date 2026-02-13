# Design Considerations & Assumptions

## Architecture

The application follows a straightforward layered architecture:

**Controller → Service → Repository** with a dedicated **BankClient** for external communication and a **PaymentRequestValidator** for input validation.

Each layer has a single responsibility:
- **Controller** — HTTP concerns (request/response mapping, status codes)
- **Service** — Business logic (orchestrates validation, bank call, storage)
- **BankClient** — Encapsulates the HTTP call to the acquiring bank
- **PaymentRequestValidator** — Encapsulates all input validation rules
- **Repository** — In-memory payment storage

This separation keeps each class focused and independently testable without adding unnecessary abstractions.

## Key Design Decisions

### Card number handling

The merchant sends the full card number in the POST request because the acquiring bank requires it. However, the full card number is never stored or returned — only the last four digits are persisted in the response object and repository. The last-four value is kept as a **string** to preserve leading zeros (e.g., `0007`). This follows PCI compliance principles: the gateway processes the card number transiently and discards it after the bank call.

### CVV as String

The CVV field is typed as `String` rather than `int` to preserve leading zeros (e.g. `"012"`). An integer representation would silently drop the leading zero, producing an incorrect 2-digit CVV.

### Masked logging

`PostPaymentRequest.toString()` masks PAN/CVV, and validation logs only non-sensitive fields (card last four, currency, amount) to avoid leaking secrets.

### Validation approach

I chose a custom validator class over Jakarta Bean Validation (`@Valid` annotations) for three reasons:
1. The project does not include `spring-boot-starter-validation` as a dependency
2. The cross-field validation rule (expiry month + year must be in the future) doesn't fit neatly into single-field annotations
3. Rejected payments return a `PostPaymentResponse` body with `status: "Rejected"`, not the standard 400 error format that `MethodArgumentNotValidException` produces

The validator returns a boolean rather than throwing exceptions — the service decides how to act on the result. This keeps validation logic free of HTTP/response concerns.

### Rejected payments are not stored

When a request fails validation, the gateway returns a response with `status: "Rejected"` but does not persist it in the repository or assign an ID. Rationale: a rejected payment was never sent to the bank and therefore never processed. The GET endpoint is for retrieving previously processed payments for reconciliation purposes, so rejected requests have no place there.

### Bank error handling

If the acquiring bank returns a non-2xx response (e.g. 503 when the card number ends in 0), the `BankClient` catches the exception and returns a synthetic declined response rather than propagating the error. From the merchant's perspective, a bank failure during payment processing results in a declined payment — this is the pragmatic choice for a payment gateway where partial failure states should not leak to the merchant.

### HTTP status codes

- `200 OK` for authorized and declined payments (the request was valid and processed)
- `400 Bad Request` for rejected payments (the request itself was invalid)
- `404 Not Found` when retrieving a payment ID that doesn't exist

### Supported currencies

The spec says to validate against no more than 3 currency codes. I chose **USD**, **GBP**, and **EUR** as they are the most commonly used currencies in online payments.

### Bank authorization codes

The simulator returns an `authorization_code` for successful authorizations. The gateway does not surface or store this value because the assignment’s required response fields omit it; it is treated as bank-internal metadata.

## Assumptions

1. **No authentication/authorization** — The spec does not mention merchant authentication. In production, each request would include a merchant API key and payments would be scoped per merchant.

2. **No idempotency** — Duplicate POST requests will create separate payments. A production system would use an idempotency key to prevent double-charging.

3. **In-memory storage is acceptable** — As stated in the spec, no real database is needed. The provided `PaymentsRepository` using a `HashMap` is sufficient. Data is lost on restart.

4. **Single-threaded safety is acceptable** — The `HashMap` in the repository is not thread-safe. For this exercise scope, this is fine. A production system would use `ConcurrentHashMap` or a real database.

5. **Bank simulator is always at a configured URL** — The bank URL is externalized in `application.properties` so it can be overridden per environment.

6. **Amount is always a positive integer** — Representing the minor currency unit (e.g. cents). Zero and negative amounts are rejected.

7. **Expiry date must be strictly in the future** — A card expiring in the current month is treated as expired. This is a conservative approach; some payment systems accept cards until the end of their expiry month.

## Test Strategy

**Unit tests (31 tests)** — `PaymentRequestValidatorTest` covers every validation rule edge case in isolation. No Spring context is loaded, so these run in milliseconds.

**Integration tests (11 tests)** — `PaymentGatewayControllerTest` uses `@SpringBootTest` with `MockMvc` to test the full HTTP request/response cycle. The `BankClient` is mocked with `@MockBean` so tests don't require the bank simulator to be running. Tests cover:
- GET: successful retrieval, 404 for missing payment
- POST: authorized, declined, and various rejection scenarios (bad card number, expired card, invalid currency, invalid CVV, zero amount)
- Round-trip: POST a payment then GET it by ID to verify storage works end-to-end
