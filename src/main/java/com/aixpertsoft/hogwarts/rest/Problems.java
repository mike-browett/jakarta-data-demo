package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.service.Conflict;
import com.aixpertsoft.hogwarts.service.NotFound;
import com.aixpertsoft.hogwarts.service.RuleViolation;
import jakarta.data.exceptions.DataException;
import jakarta.data.exceptions.EmptyResultException;
import jakarta.data.exceptions.EntityExistsException;
import jakarta.data.exceptions.OptimisticLockingFailureException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * The exceptions of the services and of Jakarta Data as HTTP answers. Jakarta Data has its own exceptions:
 * OptimisticLockingFailureException (a stale changeCount), EntityExistsException, EmptyResultException, and
 * DataException for the rest (a unique constraint, for one).
 */
@Provider
public class Problems implements ExceptionMapper<RuntimeException> {

    private static final System.Logger LOG = System.getLogger(Problems.class.getName());

    @Override
    public Response toResponse(RuntimeException e) {
        if (e instanceof WebApplicationException w) {
            Response r = w.getResponse();
            return problem(r.getStatus(), "http" + r.getStatus(), e.getMessage());
        }
        if (e instanceof NotFound) return problem(404, "notFound", e.getMessage());
        if (e instanceof EmptyResultException) return problem(404, "notFound", e.getMessage());
        if (e instanceof RuleViolation v) return problem(422, v.code(), e.getMessage());
        if (e instanceof Conflict c) return problem(409, c.code(), e.getMessage());
        if (e instanceof OptimisticLockingFailureException) {
            return problem(409, "staleChangeCount", "Changed meanwhile by somebody else: read it again");
        }
        if (e instanceof EntityExistsException) return problem(409, "exists", e.getMessage());
        if (e instanceof DataException && hasCause(e, org.hibernate.exception.ConstraintViolationException.class)) {
            var cause = findCause(e, org.hibernate.exception.ConstraintViolationException.class);
            return problem(409, "constraint", "Constraint " + cause.getConstraintName() + " violated");
        }
        LOG.log(System.Logger.Level.ERROR, "Unexpected error", e);
        return problem(500, "error", e.getMessage());
    }

    private static Response problem(int status, String code, String message) {
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(new Problem(status, code, message)).build();
    }

    private static boolean hasCause(Throwable e, Class<? extends Throwable> type) {
        return findCause(e, type) != null;
    }

    private static <T extends Throwable> T findCause(Throwable e, Class<T> type) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (type.isInstance(t)) return type.cast(t);
        }
        return null;
    }
}
