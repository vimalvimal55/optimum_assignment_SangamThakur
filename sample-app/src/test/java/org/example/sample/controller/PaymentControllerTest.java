package org.example.sample.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import org.example.sample.api.PaymentRequest;
import org.example.sample.api.PaymentResponse;
import org.example.sample.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class PaymentControllerTest {

    @Test
    void payShouldReturnServiceResponse() {
        PaymentService service = Mockito.mock(PaymentService.class);
        PaymentController controller = new PaymentController(service);
        PaymentRequest request = new PaymentRequest("c1", BigDecimal.ONE);
        PaymentResponse expected = new PaymentResponse("p1", "CREATED");

        when(service.pay(request)).thenReturn(expected);

        ResponseEntity<PaymentResponse> response = controller.pay(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void failShouldPropagateServiceException() {
        PaymentService service = Mockito.mock(PaymentService.class);
        PaymentController controller = new PaymentController(service);
        PaymentRequest request = new PaymentRequest("c3", BigDecimal.TEN);

        when(service.failPayment(request)).thenThrow(new IllegalStateException("forced failure"));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> controller.fail(request));
        assertEquals("forced failure", exception.getMessage());
    }

    @Test
    void handleBusinessExceptionsShouldReturnBadRequest() {
        PaymentService service = Mockito.mock(PaymentService.class);
        PaymentController controller = new PaymentController(service);

        ResponseEntity<String> response = controller.handleBusinessExceptions(new IllegalArgumentException("bad request"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("bad request", response.getBody());
    }
}

