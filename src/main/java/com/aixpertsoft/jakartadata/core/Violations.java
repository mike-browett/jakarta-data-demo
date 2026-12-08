package com.aixpertsoft.jakartadata.core;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

/**
 * Bean Validation (@NotBlank, @Pattern... on the inputs and entities) as a 400 problem. Without it RESTEasy answers
 * with its own text report.
 */
@Provider
public class Violations implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(v -> field(v.getPropertyPath().toString()) + ": " + v.getMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return Response.status(400).type(MediaType.APPLICATION_JSON)
                .entity(new Problem(400, "invalid", message)).build();
    }

    /** create.input.name → name */
    private static String field(String path) {
        return path.substring(path.lastIndexOf('.') + 1);
    }
}
