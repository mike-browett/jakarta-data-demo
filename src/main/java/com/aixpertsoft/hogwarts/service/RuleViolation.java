package com.aixpertsoft.hogwarts.service;

/** A business rule is broken (HTTP 422): a validation of the model, checked by a service before writing. */
public class RuleViolation extends RuntimeException {

    private final String code;

    public RuleViolation(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
