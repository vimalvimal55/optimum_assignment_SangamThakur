package org.example.sample.controller;

import jakarta.validation.Valid;
import org.example.audit.annotation.Auditable;
import org.example.sample.api.PaymentRequest;
import org.example.sample.api.PaymentResponse;
import org.example.sample.service.PaymentService;
import org.example.sample.support.SampleConstants;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @Auditable(action = SampleConstants.ACTION_CREATE_PAYMENT)
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.pay(request));
    }

    @PostMapping("/fail")
    @Auditable(action = SampleConstants.ACTION_FAIL_PAYMENT)
    public ResponseEntity<PaymentResponse> fail(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.failPayment(request));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<String> handleBusinessExceptions(RuntimeException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
