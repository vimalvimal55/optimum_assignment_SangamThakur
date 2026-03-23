# Audit Library Assessment

This repository contains a multi-module Maven project:

- `audit-library`: reusable Spring Boot auto-configuration library for annotation-based auditing.
- `sample-app`: demo Spring Boot application that uses the library and exposes a mock audit endpoint.

## Design Overview

### What the library does

1. Developers annotate service/controller methods with `@Auditable(action = "...")`.
2. `AuditAspect` intercepts method calls and captures:
   - action
   - class and method names
   - input arguments
   - return value OR exception message
   - start time and execution duration
3. The library builds an `AuditEvent` object.
4. `AuditHttpClient` sends the event to `POST /audit` (or configured endpoint) using `RestTemplate`.
5. If audit service is unavailable, the library logs a warning and never throws the exception upstream.

### Why this design

- Keeps business code clean and annotation-driven.
- Uses Spring Boot auto-configuration for plug-and-play integration.
- Keeps transport concerns behind `AuditEventPublisher` interface.
- Uses constants to avoid magic values in business logic.

## Module Structure

```text
assessment-parent/
  pom.xml
  audit-library/
  sample-app/
```

## Requirements Mapping

- Custom annotation with action field: `@Auditable`.
- Method interception: `AuditAspect` with timing, args, result/exception capture.
- External audit client: `AuditHttpClient` (`RestTemplate`).
- Failure resilience: warning log only, no upstream exception.
- Developer experience: only annotate methods in app code.
- Library integration test: `audit-library/src/test/java/org/example/audit/integration/AuditLibraryIntegrationTest.java` validates end-to-end annotation interception with Spring auto-configuration.

## Run Instructions

Build everything:

```powershell
mvn clean package
```

Run sample app:

```powershell
java -jar sample-app/target/sample-app-1.0-SNAPSHOT.jar
```

Trigger success flow:

```powershell
curl -X POST http://localhost:8080/api/payments -H "Content-Type: application/json" -d '{"customerId":"c1","amount":100.00}'
```

Trigger failure flow:

```powershell
curl -X POST http://localhost:8080/api/payments/fail -H "Content-Type: application/json" -d '{"customerId":"c2","amount":10.00}'
```

Expected failure response: HTTP `400` with the business error message in response body.

View captured audit events in mock service:

```powershell
curl http://localhost:8080/mock-audit/events
```

## Quick Verification Flow (Postman or curl)

Run these in order:

1. `DELETE /mock-audit/events` to clear old events.
2. `GET /mock-audit/events` should return `[]` (empty is expected before business calls).
3. `POST /api/payments` (success path).
4. `POST /api/payments/fail` (failure path).
5. `GET /mock-audit/events` should now contain both `CREATE_PAYMENT` and `FAIL_PAYMENT` events.

## Troubleshooting

- If `GET /mock-audit/events` returns `[]`, trigger at least one `/api/payments` endpoint first.
- If debugger enters `.class` files, press `F9` to resume to your own breakpoints (`PaymentController`, `PaymentService`, `AuditAspect`).
- If requests fail to connect, verify the app is running on `server.port` from `sample-app/src/main/resources/application.yml`.

## Testing and Coverage

- Unit tests and integration tests are included for both modules.
- JaCoCo verification is configured in each module.

Run tests only:

```powershell
mvn test
```

Generate coverage reports:

```powershell
mvn verify
```

### Deliverables Checklist

- Complete source code with clean multi-module structure.
- Unit tests with coverage above the requested threshold.
- Integration tests for library behavior and sample-app flow.
- Working sample application with auditable endpoints and mock audit receiver.
- README with setup and design explanation.
- Build artifacts generated under `audit-library/target` and `sample-app/target`.

## 2-Page Design Note

A concise design note is available in `DESIGN_NOTE.md` (ready to export as PDF if needed for submission).
"# optimum_assignment_SangamThakur" 
