package org.example.audit.aop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.audit.annotation.Auditable;
import org.example.audit.client.AuditEventPublisher;
import org.example.audit.model.AuditEvent;
import org.example.audit.support.AuditConstants;
import org.example.audit.support.AuditSerializationSupport;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class AuditAspectTest {

    @Test
    void auditMethodShouldPublishSuccessEvent() throws Throwable {
        AuditEventPublisher publisher = Mockito.mock(AuditEventPublisher.class);
        AuditSerializationSupport serializer = Mockito.mock(AuditSerializationSupport.class);
        MutableClock clock = new MutableClock(1_000L);
        AuditAspect aspect = new AuditAspect(publisher, serializer, clock);

        ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
        MethodSignature signature = Mockito.mock(MethodSignature.class);
        Auditable auditable = annotation("CREATE");

        when(joinPoint.getArgs()).thenReturn(new Object[]{"id-1"});
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringTypeName()).thenReturn("org.example.Service");
        when(signature.getName()).thenReturn("create");
        when(serializer.serializeMethodArguments(any())).thenReturn("[\"id-1\"]");
        when(serializer.serializeValue("OK")).thenReturn("\"OK\"");
        when(joinPoint.proceed()).thenAnswer(invocation -> {
            clock.advanceMillis(25L);
            return "OK";
        });

        Object result = aspect.interceptAuditedMethod(joinPoint, auditable);

        assertSame("OK", result);
        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(publisher).publishAuditEvent(eventCaptor.capture());
        AuditEvent event = eventCaptor.getValue();
        assertEquals("CREATE", event.action());
        assertEquals(AuditConstants.STATUS_SUCCESS, event.status());
        assertEquals("\"OK\"", event.returnValue());
        assertEquals(25L, event.durationMs());
    }

    @Test
    void auditMethodShouldPublishFailureEventAndRethrow() throws Throwable {
        AuditEventPublisher publisher = Mockito.mock(AuditEventPublisher.class);
        AuditSerializationSupport serializer = Mockito.mock(AuditSerializationSupport.class);
        MutableClock clock = new MutableClock(2_000L);
        AuditAspect aspect = new AuditAspect(publisher, serializer, clock);

        ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
        MethodSignature signature = Mockito.mock(MethodSignature.class);
        Auditable auditable = annotation("DELETE");

        when(joinPoint.getArgs()).thenReturn(new Object[]{"id-2"});
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringTypeName()).thenReturn("org.example.Service");
        when(signature.getName()).thenReturn("delete");
        when(serializer.serializeMethodArguments(any())).thenReturn("[\"id-2\"]");
        when(joinPoint.proceed()).thenAnswer(invocation -> {
            clock.advanceMillis(11L);
            throw new IllegalStateException();
        });

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> aspect.interceptAuditedMethod(joinPoint, auditable));
        assertEquals(null, thrown.getMessage());

        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(publisher).publishAuditEvent(eventCaptor.capture());
        AuditEvent event = eventCaptor.getValue();
        assertEquals("DELETE", event.action());
        assertEquals(AuditConstants.STATUS_FAILURE, event.status());
        assertEquals(AuditConstants.UNKNOWN_VALUE, event.errorMessage());
        assertEquals(11L, event.durationMs());
    }

    @Test
    void auditMethodShouldUseOriginalErrorMessageWhenPresent() throws Throwable {
        AuditEventPublisher publisher = Mockito.mock(AuditEventPublisher.class);
        AuditSerializationSupport serializer = Mockito.mock(AuditSerializationSupport.class);
        MutableClock clock = new MutableClock(3_000L);
        AuditAspect aspect = new AuditAspect(publisher, serializer, clock);

        ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
        MethodSignature signature = Mockito.mock(MethodSignature.class);
        Auditable auditable = annotation("UPDATE");

        when(joinPoint.getArgs()).thenReturn(new Object[]{"id-3"});
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringTypeName()).thenReturn("org.example.Service");
        when(signature.getName()).thenReturn("update");
        when(serializer.serializeMethodArguments(any())).thenReturn("[\"id-3\"]");
        when(joinPoint.proceed()).thenAnswer(invocation -> {
            clock.advanceMillis(7L);
            throw new IllegalStateException("update failed");
        });

        assertThrows(IllegalStateException.class, () -> aspect.interceptAuditedMethod(joinPoint, auditable));

        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(publisher).publishAuditEvent(eventCaptor.capture());
        AuditEvent event = eventCaptor.getValue();
        assertEquals("update failed", event.errorMessage());
        assertEquals(AuditConstants.STATUS_FAILURE, event.status());
        assertEquals(7L, event.durationMs());
    }

    private Auditable annotation(String action) throws NoSuchMethodException {
        Method method = AnnotationHolder.class.getDeclaredMethod("sample");
        method.getAnnotation(Auditable.class);
        return new Auditable() {
            @Override
            public Class<Auditable> annotationType() {
                return Auditable.class;
            }

            @Override
            public String action() {
                return action;
            }
        };
    }

    private static class AnnotationHolder {
        @Auditable(action = "DEFAULT")
        void sample() {
        }
    }

    private static final class MutableClock extends Clock {

        private long currentMillis;

        private MutableClock(long currentMillis) {
            this.currentMillis = currentMillis;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(currentMillis);
        }

        @Override
        public long millis() {
            return currentMillis;
        }

        private void advanceMillis(long step) {
            currentMillis += step;
        }
    }
}

