package com.aixpertsoft.jakartadata.core;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business rules are broken (HTTP 422): one, or all those the validators found. The code is the first one's; the
 * message joins them all.
 */
public class RuleViolation extends RuntimeException {

    /** A broken rule: a code a client can test, a message for people. */
    public record Violation(String code, String message) {
    }

    private final List<Violation> violations;

    public RuleViolation(String code, String message) {
        this(List.of(new Violation(code, message)));
    }

    public RuleViolation(List<Violation> violations) {
        super(violations.stream().map(Violation::message).collect(Collectors.joining("; ")));
        this.violations = List.copyOf(violations);
    }

    public String code() {
        return violations.getFirst().code();
    }

    public List<Violation> violations() {
        return violations;
    }
}
