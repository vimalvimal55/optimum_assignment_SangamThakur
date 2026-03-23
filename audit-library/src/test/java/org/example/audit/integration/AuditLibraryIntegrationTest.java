package org.example.audit.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.example.audit.annotation.Auditable;
import org.example.audit.client.AuditEventPublisher;
import org.example.audit.model.AuditEvent;
import org.example.audit.support.AuditConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@SpringBootTest(classes = AuditLibraryIntegrationTest.TestApplication.class)
class AuditLibraryIntegrationTest {

    @Autowired
    private DemoService demoService;

    @Autowired
    private CapturingAuditPublisher publisher;

    @BeforeEach
    void clearEvents() {
        publisher.clear();
    }

    @Test
    void annotatedMethodShouldPublishSuccessAuditEvent() {
        String response = demoService.success("p-100");

        assertEquals("OK-p-100", response);
        AuditEvent event = publisher.lastEvent();
        assertNotNull(event);
        assertEquals("CREATE_PAYMENT", event.action());
        assertEquals(AuditConstants.STATUS_SUCCESS, event.status());
        assertNotNull(event.returnValue());
    }

    @Test
    void annotatedMethodShouldPublishFailureAuditEvent() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> demoService.fail("p-200"));

        assertEquals("forced failure for p-200", exception.getMessage());
        AuditEvent event = publisher.lastEvent();
        assertNotNull(event);
        assertEquals("FAIL_PAYMENT", event.action());
        assertEquals(AuditConstants.STATUS_FAILURE, event.status());
        assertEquals("forced failure for p-200", event.errorMessage());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication {

        @Bean
        CapturingAuditPublisher auditEventPublisher() {
            return new CapturingAuditPublisher();
        }

        @Bean
        DemoService demoService() {
            return new DemoService();
        }
    }

    @Service
    static class DemoService {

        @Auditable(action = "CREATE_PAYMENT")
        public String success(String paymentId) {
            return "OK-" + paymentId;
        }

        @Auditable(action = "FAIL_PAYMENT")
        public String fail(String paymentId) {
            throw new IllegalStateException("forced failure for " + paymentId);
        }
    }

    static class CapturingAuditPublisher implements AuditEventPublisher {

        private final CopyOnWriteArrayList<AuditEvent> events = new CopyOnWriteArrayList<>();

        @Override
        public void publishAuditEvent(AuditEvent event) {
            events.add(event);
        }

        void clear() {
            events.clear();
        }

        AuditEvent lastEvent() {
            List<AuditEvent> snapshot = List.copyOf(events);
            return snapshot.isEmpty() ? null : snapshot.get(snapshot.size() - 1);
        }
    }
}
