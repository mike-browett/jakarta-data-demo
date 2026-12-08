package com.aixpertsoft.jakartadata.core.events;

/** An entity was updated (in the transaction, after the update statement), with what changed: before and after. */
public record EntityUpdated<T>(T entity, Changes changes) implements EntityEvent<T> {
}
