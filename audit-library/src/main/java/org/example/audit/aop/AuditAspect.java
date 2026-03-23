package org.example.audit.aop;

import java.time.Clock;
import java.time.Instant;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.audit.annotation.Auditable;
import org.example.audit.client.AuditEventPublisher;
import org.example.audit.model.AuditEvent;
import org.example.audit.support.AuditConstants;
import org.example.audit.support.AuditSerializationSupport;

@Aspect
public class AuditAspect {

    private final AuditEventPublisher auditEventPublisher;
    private final AuditSerializationSupport auditSerializationSupport;
    private final Clock auditClock;

    public AuditAspect(
            AuditEventPublisher auditEventPublisher,
            AuditSerializationSupport auditSerializationSupport,
            Clock auditClock
    ) {
        this.auditEventPublisher = auditEventPublisher;
        this.auditSerializationSupport = auditSerializationSupport;
        this.auditClock = auditClock;
    }

    @Around("@annotation(auditable)")
    public Object interceptAuditedMethod(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        Instant startTime = Instant.now(auditClock);
        long startMillis = auditClock.millis();
        String serializedArguments = auditSerializationSupport.serializeMethodArguments(joinPoint.getArgs());

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringTypeName();
        String methodName = signature.getName();

        try {
            Object returnValue = joinPoint.proceed();
            long executionDurationMs = auditClock.millis() - startMillis;
            auditEventPublisher.publishAuditEvent(buildAuditEvent(
                    auditable.action(),
                    className,
                    methodName,
                    startTime,
                    executionDurationMs,
                    AuditConstants.STATUS_SUCCESS,
                    serializedArguments,
                    auditSerializationSupport.serializeValue(returnValue),
                    null
            ));
            return returnValue;
        } catch (Throwable throwable) {
            long executionDurationMs = auditClock.millis() - startMillis;
            auditEventPublisher.publishAuditEvent(buildAuditEvent(
                    auditable.action(),
                    className,
                    methodName,
                    startTime,
                    executionDurationMs,
                    AuditConstants.STATUS_FAILURE,
                    serializedArguments,
                    null,
                    throwable.getMessage() == null ? AuditConstants.UNKNOWN_VALUE : throwable.getMessage()
            ));
            throw throwable;
        }
    }

    private AuditEvent buildAuditEvent(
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
        return new AuditEvent(action, className, methodName, startTime, durationMs, status, parameters, returnValue, errorMessage);
    }
}
