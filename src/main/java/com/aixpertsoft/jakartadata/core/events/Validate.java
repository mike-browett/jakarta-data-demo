package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.DataObject;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * On a method of a container bean: a validator of the entity class (and its subclasses): before an insert or a modification is written. Registered at
 * start-up by {@link EntityListenerStartup}, as {@link EntityListeners} would register it in code. The method is not
 * private and has one parameter:
 * {@code void check(Validation<Wizard> v)}.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Validate {

    Class<? extends DataObject> value();

    /** The order among the listeners of the same event: the lowest first, then in the order of registration. */
    int priority() default 0;
}
