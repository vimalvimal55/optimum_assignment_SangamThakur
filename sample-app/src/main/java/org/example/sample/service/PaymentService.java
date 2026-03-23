package org.example.sample.service;

import java.util.UUID;
import org.example.sample.api.PaymentRequest;
import org.example.sample.api.PaymentResponse;
import org.example.sample.support.SampleConstants;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    public PaymentResponse pay(PaymentRequest request) {
        if (request.amount().signum() <= 0) {
            throw new IllegalArgumentException(SampleConstants.ERROR_AMOUNT_REQUIRED);
        }
        String paymentId = UUID.randomUUID().toString();
        return new PaymentResponse(paymentId, SampleConstants.PAYMENT_STATUS_CREATED);
    }

    public PaymentResponse failPayment(PaymentRequest request) {
        throw new IllegalStateException(SampleConstants.PAYMENT_FAILURE_MESSAGE + " for customer " + request.customerId());
    }
}
