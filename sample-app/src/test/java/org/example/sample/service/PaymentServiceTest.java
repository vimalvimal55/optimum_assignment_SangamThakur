package org.example.sample.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.example.sample.api.PaymentRequest;
import org.example.sample.api.PaymentResponse;
import org.example.sample.support.SampleConstants;
import org.junit.jupiter.api.Test;

class PaymentServiceTest {

    private final PaymentService paymentService = new PaymentService();

    @Test
    void payShouldCreatePaymentResponse() {
        PaymentRequest request = new PaymentRequest("cust-1", BigDecimal.ONE);

        PaymentResponse response = paymentService.pay(request);

        assertNotNull(response.paymentId());
        assertEquals(SampleConstants.PAYMENT_STATUS_CREATED, response.status());
        assertEquals("cust-1", request.customerId());
        assertEquals(BigDecimal.ONE, request.amount());
    }

    @Test
    void payShouldRejectNonPositiveAmount() {
        PaymentRequest request = new PaymentRequest("cust-2", BigDecimal.ZERO);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> paymentService.pay(request));

        assertEquals(SampleConstants.ERROR_AMOUNT_REQUIRED, exception.getMessage());
    }

    @Test
    void failPaymentShouldThrowExpectedException() {
        PaymentRequest request = new PaymentRequest("cust-3", BigDecimal.TEN);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> paymentService.failPayment(request));

        assertEquals(SampleConstants.PAYMENT_FAILURE_MESSAGE + " for customer cust-3", exception.getMessage());
    }
}

