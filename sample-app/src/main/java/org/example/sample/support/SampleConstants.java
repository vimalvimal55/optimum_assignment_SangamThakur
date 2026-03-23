package org.example.sample.support;

public final class SampleConstants {

    private SampleConstants() {
    }

    public static final String ACTION_CREATE_PAYMENT = "CREATE_PAYMENT";
    public static final String ACTION_FAIL_PAYMENT = "FAIL_PAYMENT";
    public static final String PAYMENT_STATUS_CREATED = "CREATED";
    public static final String PAYMENT_FAILURE_MESSAGE = "Payment processing failed";
    public static final String ERROR_AMOUNT_REQUIRED = "Amount must be greater than zero";
    public static final int MOCK_AUDIT_MAX_EVENTS = 200;
}
