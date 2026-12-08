package com.aixpertsoft.jakartadata.core.events;

/**
 * A change of an entity, as listeners see it. {@link EntityCreated}, {@link EntityUpdated} and {@link EntityDeleted}
 * come right after the write, in the transaction (synchronous: an exception rolls the transaction back);
 * {@link EntityCommitted} comes after the commit, synchronous or asynchronous, never after a rollback.
 */
public sealed interface EntityEvent<T> permits EntityCreated, EntityUpdated, EntityDeleted, EntityCommitted {

    T entity();
}
