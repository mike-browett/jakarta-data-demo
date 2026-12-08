package com.aixpertsoft.jakartadata.core.events;

/**
 * A write of an entity, as the handlers of the phase {@link Phase#IN_TRANSACTION} see it: right after the write, in the
 * transaction, with the managed entity. After the commit, handlers get {@link Committed} instead.
 */
public sealed interface EntityEvent<T> permits EntityCreated, EntityModified, EntityDeleted {

    T entity();
}
