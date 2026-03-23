package org.example.audit.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Clock;
import org.example.audit.aop.AuditAspect;
import org.example.audit.client.AuditEventPublisher;
import org.example.audit.support.AuditSerializationSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

class AuditConfigurationTest {

    @Test
    void autoConfigurationShouldCreateRequiredBeans() {
        AuditAutoConfiguration configuration = new AuditAutoConfiguration();
        RestTemplate restTemplate = configuration.auditRestTemplate(new RestTemplateBuilder());
        Clock clock = configuration.auditClock();

        assertNotNull(restTemplate);
        assertNotNull(clock);

        AuditProperties properties = new AuditProperties();
        properties.setBaseUrl("http://localhost:8080");
        properties.setEndpoint("/audit");

        AuditEventPublisher publisher = configuration.auditEventPublisher(restTemplate, properties);
        assertNotNull(publisher);

        AuditSerializationSupport serializationSupport = configuration.auditSerializationSupport(new com.fasterxml.jackson.databind.ObjectMapper());
        assertNotNull(serializationSupport);

        AuditAspect aspect = configuration.auditAspect(publisher, serializationSupport, clock);
        assertNotNull(aspect);
    }
}
