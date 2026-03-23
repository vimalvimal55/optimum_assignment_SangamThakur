package org.example.sample.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record PaymentRequest(
        @NotBlank String customerId,
        @DecimalMin(value = "0.01") BigDecimal amount
) {
}

