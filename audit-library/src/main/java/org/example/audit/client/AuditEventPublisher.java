package org.example.audit.client;

import org.example.audit.model.AuditEvent;

public interface AuditEventPublisher {
    void publishAuditEvent(AuditEvent auditEvent);
}
