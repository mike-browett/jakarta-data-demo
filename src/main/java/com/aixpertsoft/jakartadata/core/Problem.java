package com.aixpertsoft.jakartadata.core;

import java.util.List;

/**
 * An error as JSON: the HTTP status, a code a client can test, a message for people; for broken business rules (422),
 * all of them.
 */
public record Problem(int status, String code, String message, List<RuleViolation.Violation> violations) {

    public Problem(int status, String code, String message) {
        this(status, code, message, null);
    }
}
