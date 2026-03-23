# Design Note (Submission Companion)

## 1. Architecture Decisions

### AOP-based auditing
The core requirement is to make auditing feel transparent to app developers. A custom `@Auditable` annotation plus an AOP `@Around` advice provides this experience with near-zero developer effort.

### Reusable library with auto-configuration
The library is packaged separately as `audit-library`. It auto-registers its beans through Spring Boot auto-configuration imports, so applications only add the dependency and annotate methods.

### Transport choice: RestTemplate
`RestTemplate` was selected for simplicity and broad familiarity in enterprise codebases. The implementation is intentionally minimal and easy to maintain for assessment scope.

### Failure resilience
The audit client catches `RestClientException`, logs a warning, and returns. This guarantees business flow is never blocked by audit system outages.

## 2. Data Contract

`AuditEvent` includes:
- action
- class/method names
- start time
- execution duration
- status (`SUCCESS` / `FAILURE`)
- serialized parameters
- serialized return value
- error message

This payload gives operational traceability while remaining lightweight.

## 3. Developer Experience

Application developers only do this:

```java
@Auditable(action = "CREATE_PAYMENT")
public PaymentResponse pay(PaymentRequest req) { ... }
```

No explicit client calls, no manual timers, and no repeated boilerplate.

## 4. Testing Strategy

### audit-library
- Unit tests for serialization utility, aspect success/failure paths, HTTP client resilience, and configuration.

### sample-app
- Unit tests for business service and supporting classes.
- Integration test proving:
  1. request hits app endpoint,
  2. aspect creates audit event,
  3. event is posted to mock audit endpoint,
  4. both success and failure actions are captured.

### Coverage
JaCoCo check is configured in both modules to enforce a strict high-coverage threshold.

## 5. Complexity and Code Quality

- Interception path is O(n) with respect to serialized input size.
- HTTP dispatch is O(1) per event excluding network latency.
- Clear naming, small focused classes, and constants prevent magic values.
- Java 17 records reduce boilerplate for DTOs while keeping code easy to understand.
