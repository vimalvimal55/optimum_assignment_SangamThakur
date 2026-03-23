package org.example.audit.support;

public final class AuditConstants {

    private AuditConstants() {
    }

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILURE = "FAILURE";
    public static final String DEFAULT_ENDPOINT = "/audit";
    public static final String DEFAULT_BASE_URL = "http://localhost:8080";
    public static final String UNKNOWN_VALUE = "<unknown>";
    public static final String SERIALIZATION_FALLBACK_PREFIX = "serialization_failed:";
}

