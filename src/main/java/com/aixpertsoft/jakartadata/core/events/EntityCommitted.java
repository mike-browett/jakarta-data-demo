package com.aixpertsoft.jakartadata.core.events;

/**
 * A change of an entity, once its transaction has committed: one per entity written. The entity is detached (what was
 * not loaded is not loaded any more); changes: what an update changed, empty for a create or a delete.
 */
public record EntityCommitted<T>(Kind kind, T entity, Changes changes) implements EntityEvent<T> {

    public enum Kind { CREATED, UPDATED, DELETED }
}
