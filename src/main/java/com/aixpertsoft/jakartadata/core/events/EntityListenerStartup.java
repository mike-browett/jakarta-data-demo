package com.aixpertsoft.jakartadata.core.events;

import jakarta.annotation.Priority;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedExecutorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.interceptor.Interceptor;

/**
 * At start-up, before the application's own start-up observers (the demo data writes entities): resets the registry
 * and lets every {@link EntityListenerRegistrar} register its listeners. Asynchronous listeners run in the
 * container's default managed executor.
 */
@ApplicationScoped
public class EntityListenerStartup {

    @Inject
    @Any
    Instance<EntityListenerRegistrar> registrars;

    @Resource
    ManagedExecutorService executor;

    void start(@Observes @Priority(Interceptor.Priority.LIBRARY_BEFORE) Startup startup) {
        EntityListeners.INSTANCE.reset(executor);
        for (EntityListenerRegistrar registrar : registrars) {
            registrar.register(EntityListeners.INSTANCE);
        }
    }
}
