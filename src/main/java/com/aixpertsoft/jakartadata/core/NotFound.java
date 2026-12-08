package com.aixpertsoft.jakartadata.core;

import java.util.UUID;

/** No such object (HTTP 404). */
public class NotFound extends RuntimeException {

    public NotFound(String object, UUID id) {
        super(object + " " + id + " not found");
    }

    public NotFound(String message) {
        super(message);
    }
}
