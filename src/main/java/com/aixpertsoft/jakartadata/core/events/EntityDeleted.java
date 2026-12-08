package com.aixpertsoft.jakartadata.core.events;

/** An entity was deleted (in the transaction, after the delete statement): its last state. */
public record EntityDeleted<T>(T entity) implements EntityEvent<T> {
}
