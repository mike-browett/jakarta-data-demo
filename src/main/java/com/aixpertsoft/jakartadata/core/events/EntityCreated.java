package com.aixpertsoft.jakartadata.core.events;

/** An entity was inserted (in the transaction, after the insert statement). */
public record EntityCreated<T>(T entity) implements EntityEvent<T> {
}
