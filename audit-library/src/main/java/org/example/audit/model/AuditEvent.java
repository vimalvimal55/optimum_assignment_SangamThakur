package org.example.audit.model;

import java.time.Instant;

public record AuditEvent(
        String action,
        String className,
        String methodName,
        Instant startTime,
        long durationMs,
        String status,
        String parameters,
        String returnValue,
        String errorMessage
) {
}

