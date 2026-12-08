package com.aixpertsoft.jakartadata.core.events;

/** An entity was modified (in the transaction, after the update statement), with what changed: before and after. */
public record EntityModified<T>(T entity, Changes changes) implements EntityEvent<T> {
}
