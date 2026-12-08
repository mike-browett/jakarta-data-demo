package com.aixpertsoft.jakartadata.core;

import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.sql.SQLException;

/**
 * The exceptions of the DAOs, of the entity listeners, of JPA and JDBC as HTTP answers. Ours are looked for in the
 * causes too: an exception can come wrapped (a rollback at the commit, for one).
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
        if (findCause(e, NotFound.class) instanceof NotFound n) return problem(404, "notFound", n.getMessage());
        if (findCause(e, RuleViolation.class) instanceof RuleViolation v) {
            return Response.status(422).type(MediaType.APPLICATION_JSON)
                    .entity(new Problem(422, v.code(), v.getMessage(), v.violations())).build();
        }
        if (findCause(e, Conflict.class) instanceof Conflict c) return problem(409, c.code(), c.getMessage());
        if (findCause(e, OptimisticLockException.class) != null) {
            return problem(409, "staleChangeCount", "Changed meanwhile by somebody else: read it again");
        }
        // integrity constraints by their SQL state (standard JDBC): 23505 unique, other 23xxx (foreign key, not null, check)
        if (findCause(e, SQLException.class) instanceof SQLException sql && sql.getSQLState() != null
                && sql.getSQLState().startsWith("23")) {
            if (sql.getSQLState().equals("23505")) return problem(409, "exists", "Exists already");
            return problem(409, "constraint", "Constraint violated");
        }
        LOG.log(System.Logger.Level.ERROR, "Unexpected error", e);
        return problem(500, "error", e.getMessage());
    }

    private static Response problem(int status, String code, String message) {
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(new Problem(status, code, message)).build();
    }

    private static <T extends Throwable> T findCause(Throwable e, Class<T> type) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (type.isInstance(t)) return type.cast(t);
        }
        return null;
    }
}
