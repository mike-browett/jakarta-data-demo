package com.aixpertsoft.hogwarts.service;

/** The request conflicts with the data (HTTP 409), e.g. a delete restricted by a relation. */
public class Conflict extends RuntimeException {

    private final String code;

    public Conflict(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
