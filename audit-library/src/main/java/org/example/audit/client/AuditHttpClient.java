package org.example.audit.client;

import org.example.audit.model.AuditEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

public class AuditHttpClient implements AuditEventPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditHttpClient.class);

    private final RestTemplate restTemplate;
    private final String auditUrl;

    public AuditHttpClient(RestTemplate restTemplate, String auditUrl) {
        this.restTemplate = restTemplate;
        this.auditUrl = auditUrl;
    }

    @Override
    public void publishAuditEvent(AuditEvent auditEvent) {
        try {
            restTemplate.exchange(auditUrl, HttpMethod.POST, new HttpEntity<>(auditEvent), Void.class);
        } catch (RestClientException exception) {
            LOGGER.warn("Audit service is unavailable. Request was skipped. reason={}", exception.getMessage());
        }
    }
}
