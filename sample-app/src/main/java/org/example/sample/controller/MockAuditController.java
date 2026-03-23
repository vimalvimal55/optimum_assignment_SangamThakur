package org.example.sample.controller;

import java.util.List;
import org.example.audit.model.AuditEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MockAuditController {

    private final MockAuditStore store;

    public MockAuditController(MockAuditStore store) {
        this.store = store;
    }

    @PostMapping("/audit")
    public ResponseEntity<Void> capture(@RequestBody AuditEvent event) {
        store.add(event);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/mock-audit/events")
    public ResponseEntity<List<AuditEvent>> events() {
        return ResponseEntity.ok(store.readAll());
    }

    @DeleteMapping("/mock-audit/events")
    public ResponseEntity<Void> clear() {
        store.clear();
        return ResponseEntity.noContent().build();
    }
}
