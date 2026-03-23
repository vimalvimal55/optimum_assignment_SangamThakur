package org.example.sample.controller;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.example.audit.model.AuditEvent;
import org.example.sample.support.SampleConstants;
import org.springframework.stereotype.Component;

@Component
public class MockAuditStore {

    private final Deque<AuditEvent> events = new ArrayDeque<>();

    public synchronized void add(AuditEvent event) {
        while (events.size() >= SampleConstants.MOCK_AUDIT_MAX_EVENTS) {
            events.pollFirst();
        }
        events.addLast(event);
    }

    public synchronized List<AuditEvent> readAll() {
        return List.copyOf(events);
    }

    public synchronized void clear() {
        events.clear();
    }
}
