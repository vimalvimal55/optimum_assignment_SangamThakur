package org.example.audit.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.example.audit.model.AuditEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(OutputCaptureExtension.class)
class AuditHttpClientTest {

    private static final String AUDIT_URL = "http://localhost:8080/audit";

    @Test
    void publishShouldCallAuditEndpoint() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        AuditHttpClient client = new AuditHttpClient(restTemplate, AUDIT_URL);

        server.expect(requestTo(AUDIT_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        client.publishAuditEvent(sampleEvent());

        server.verify();
    }

    @Test
    void publishShouldSwallowErrorsWhenAuditServiceFails(CapturedOutput output) {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        AuditHttpClient client = new AuditHttpClient(restTemplate, AUDIT_URL);

        server.expect(requestTo(AUDIT_URL))
                .andRespond(withServerError());

        assertDoesNotThrow(() -> client.publishAuditEvent(sampleEvent()));
        assertTrue(output.getOut().contains("Audit service is unavailable"));
        server.verify();
    }

    private AuditEvent sampleEvent() {
        return new AuditEvent("ACTION", "Clazz", "method", Instant.EPOCH, 10L, "SUCCESS", "[]", "{}", null);
    }
}
