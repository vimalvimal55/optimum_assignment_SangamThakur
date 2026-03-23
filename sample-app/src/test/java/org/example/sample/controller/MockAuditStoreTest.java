package org.example.sample.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import org.example.audit.model.AuditEvent;
import org.example.sample.support.SampleConstants;
import org.junit.jupiter.api.Test;

class MockAuditStoreTest {

    @Test
    void addShouldEvictOldestEventWhenStoreReachesCapacity() {
        MockAuditStore store = new MockAuditStore();

        for (int index = 0; index <= SampleConstants.MOCK_AUDIT_MAX_EVENTS; index++) {
            store.add(new AuditEvent(
                    "ACTION_" + index,
                    "PaymentService",
                    "pay",
                    Instant.EPOCH,
                    1L,
                    "SUCCESS",
                    "[]",
                    "{}",
                    null
            ));
        }

        List<AuditEvent> events = store.readAll();

        assertEquals(SampleConstants.MOCK_AUDIT_MAX_EVENTS, events.size());
        assertEquals("ACTION_1", events.get(0).action());
    }
}

