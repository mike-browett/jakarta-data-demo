package com.aixpertsoft.jakartadata.core.events;

/**
 * Registers validators and handlers in code, the other way besides the annotations ({@link Validate},
 * {@link OnCreated}, ...). A container bean that implements it is called at start-up by {@link EntityListenerStartup};
 * any other code calls {@code register(EntityListeners.get())} itself, when it wants.
 */
public interface ListenerRegistree {

    void register(EntityListeners listeners);
}
