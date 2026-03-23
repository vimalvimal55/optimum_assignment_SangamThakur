package org.example.audit.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Duration;
import org.example.audit.aop.AuditAspect;
import org.example.audit.client.AuditEventPublisher;
import org.example.audit.client.AuditHttpClient;
import org.example.audit.support.AuditSerializationSupport;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@AutoConfiguration
@EnableConfigurationProperties(AuditProperties.class)
public class AuditAutoConfiguration {

    private static final Duration AUDIT_CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration AUDIT_READ_TIMEOUT = Duration.ofSeconds(2);

    @Bean
    @ConditionalOnMissingBean
    public Clock auditClock() {
        return Clock.systemUTC();
    }

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate auditRestTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(AUDIT_CONNECT_TIMEOUT)
                .setReadTimeout(AUDIT_READ_TIMEOUT)
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public AuditSerializationSupport auditSerializationSupport(ObjectMapper objectMapper) {
        return new AuditSerializationSupport(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean(AuditEventPublisher.class)
    public AuditEventPublisher auditEventPublisher(RestTemplate auditRestTemplate, AuditProperties properties) {
        String auditUrl = properties.getBaseUrl() + properties.getEndpoint();
        return new AuditHttpClient(auditRestTemplate, auditUrl);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuditAspect auditAspect(
            AuditEventPublisher auditEventPublisher,
            AuditSerializationSupport serializationSupport,
            Clock auditClock
    ) {
        return new AuditAspect(auditEventPublisher, serializationSupport, auditClock);
    }
}
