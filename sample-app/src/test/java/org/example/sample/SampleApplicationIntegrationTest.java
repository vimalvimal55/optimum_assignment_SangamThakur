package org.example.sample;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.example.audit.model.AuditEvent;
import org.example.audit.support.AuditConstants;
import org.example.sample.api.PaymentRequest;
import org.example.sample.api.PaymentResponse;
import org.example.sample.support.SampleConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "server.port=18080",
                "audit.base-url=http://localhost:18080"
        }
)
class SampleApplicationIntegrationTest {

    private static final String PAYMENT_API = "http://localhost:18080/api/payments";
    private static final String MOCK_AUDIT_EVENTS_API = "http://localhost:18080/mock-audit/events";

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeEach
    void clearAuditEvents() {
        restTemplate.exchange(MOCK_AUDIT_EVENTS_API, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
    }

    @Test
    void paymentEndpointsShouldGenerateAuditEvents() {
        PaymentRequest successRequest = new PaymentRequest("customer-success", BigDecimal.TEN);
        ResponseEntity<PaymentResponse> successResponse = restTemplate.postForEntity(PAYMENT_API, successRequest, PaymentResponse.class);

        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
        assertEquals(SampleConstants.PAYMENT_STATUS_CREATED, successResponse.getBody().status());

        PaymentRequest failRequest = new PaymentRequest("customer-fail", BigDecimal.ONE);
        ResponseEntity<String> failureResponse = restTemplate.postForEntity(PAYMENT_API + "/fail", failRequest, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, failureResponse.getStatusCode());
        assertTrue(failureResponse.getBody().contains(SampleConstants.PAYMENT_FAILURE_MESSAGE));

        ResponseEntity<List<AuditEvent>> eventResponse = restTemplate.exchange(
                MOCK_AUDIT_EVENTS_API,
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<List<AuditEvent>>() {
                }
        );

        List<AuditEvent> events = eventResponse.getBody();
        assertEquals(2, events.size());

        AuditEvent successEvent = events.stream()
                .filter(event -> SampleConstants.ACTION_CREATE_PAYMENT.equals(event.action()))
                .findFirst()
                .orElseThrow();
        assertEquals(AuditConstants.STATUS_SUCCESS, successEvent.status());
        assertFalse(successEvent.returnValue().isEmpty());

        AuditEvent failureEvent = events.stream()
                .filter(event -> SampleConstants.ACTION_FAIL_PAYMENT.equals(event.action()))
                .findFirst()
                .orElseThrow();
        assertEquals(AuditConstants.STATUS_FAILURE, failureEvent.status());
        assertTrue(failureEvent.errorMessage().contains(SampleConstants.PAYMENT_FAILURE_MESSAGE));
    }
}
