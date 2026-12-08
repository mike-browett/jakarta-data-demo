package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.DataObject;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * On a method of a container bean: a handler of the deletions of the entity class (and its subclasses). Registered at
 * start-up by {@link EntityListenerStartup}, as {@link EntityListeners} would register it in code. The method is not
 * private and has one parameter:
 * In the transaction: {@code void x(EntityDeleted<Wizard> e)}; after the commit: {@code void x(List<Committed<Wizard>> deleted)}.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OnDeleted {

    Class<? extends DataObject> value();

    /** When it runs: in the transaction (the default), or after the commit, synchronous or asynchronous. */
    Phase phase() default Phase.IN_TRANSACTION;

    /** The order among the listeners of the same event: the lowest first, then in the order of registration. */
    int priority() default 0;
}
