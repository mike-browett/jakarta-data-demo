package com.aixpertsoft.jakartadata.core.events;

import java.util.UUID;

/**
 * A change, once its transaction has committed: what the handlers of the phases {@link Phase#AFTER_COMMIT} and
 * {@link Phase#AFTER_COMMIT_ASYNC} get, in a list with all the changes of the transaction, one per entity (several
 * modifications of an entity are merged into one).
 *
 * <p>No entity: its persistence context is closed, and another thread may run the handler. The type and the API key
 * to read it again (in a transaction of the handler's own), and what a modification changed.
 */
public record Committed<T>(Kind kind, Class<? extends T> type, UUID id, Changes changes) {

    public enum Kind { CREATED, MODIFIED, DELETED }

    /** This change, then a later one of the same entity. */
    Committed<T> then(Committed<T> later) {
        return new Committed<>(kind, type, id, changes.then(later.changes()));
    }
}
