package com.aixpertsoft.jakartadata.core.events;

/**
 * Registers entity listeners at start-up. Implemented by container beans (they may inject DAOs for their checks);
 * {@link EntityListenerStartup} calls every one before the application does anything else.
 */
public interface EntityListenerRegistrar {

    void register(EntityListeners listeners);
}
