# Run Instructions

## Prerequisites

- Java 17
- Maven 3.8+

## Build

Run from project root (`Assessment`):

```powershell
mvn clean package
```

## Run the sample app

```powershell
java -jar sample-app/target/sample-app-1.0-SNAPSHOT.jar
```

## Quick API check

### 1) Clear previous audit events

```powershell
curl -X DELETE http://localhost:8080/mock-audit/events
```

### 2) Trigger success payment

```powershell
curl -X POST http://localhost:8080/api/payments -H "Content-Type: application/json" -d '{"customerId":"c1","amount":100.00}'
```

### 3) Trigger failure payment

```powershell
curl -X POST http://localhost:8080/api/payments/fail -H "Content-Type: application/json" -d '{"customerId":"c2","amount":10.00}'
```

### 4) Inspect captured audit events

```powershell
curl http://localhost:8080/mock-audit/events
```

Expected: list contains at least one `CREATE_PAYMENT` event with `SUCCESS` and one `FAIL_PAYMENT` event with `FAILURE`.

