package com.aixpertsoft.jakartadata.core.events;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * The entity listeners of the application, registered at start-up by the {@link EntityListenerRegistrar}s, fired by
 * {@link EntityEvents} for the DAOs' writes. One registry per class loader, that is per deployment.
 *
 * <p>An event is built only if a listener wants it: {@link #wants} is asked first, per entity class and kind of event
 * (the answer is cached). The values before an update are read only if a listener of EntityUpdated or
 * EntityCommitted wants the class; an event is kept for after the commit only if a listener of
 * {@link EntityCommitted} wants it.
 */
public final class EntityListeners {

    public static final EntityListeners INSTANCE = new EntityListeners();

    private static final System.Logger LOG = System.getLogger(EntityListeners.class.getName());

    /** How a listener of {@link EntityCommitted} runs: in the committing thread, or in the managed executor. */
    public enum Delivery { SYNC, ASYNC }

    private record Listener(String name, Class<?> type, Class<?> kind, Delivery delivery, Consumer<Object> action) {
    }

    private record Key(Class<?> type, Class<?> kind) {
    }

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Map<Key, List<Listener>> matching = new ConcurrentHashMap<>();
    private volatile Executor executor = Runnable::run;

    private EntityListeners() {
    }

    // ---- registration (the registrars, at start-up) ----

    /** After the insert, in the transaction: throw to refuse (the transaction rolls back). */
    public <T> void onCreated(Class<T> type, String name, Consumer<EntityCreated<T>> listener) {
        add(name, type, EntityCreated.class, Delivery.SYNC, listener);
    }

    /** After the update, in the transaction, with what changed: throw to refuse. */
    public <T> void onUpdated(Class<T> type, String name, Consumer<EntityUpdated<T>> listener) {
        add(name, type, EntityUpdated.class, Delivery.SYNC, listener);
    }

    /** After the delete, in the transaction: throw to refuse. */
    public <T> void onDeleted(Class<T> type, String name, Consumer<EntityDeleted<T>> listener) {
        add(name, type, EntityDeleted.class, Delivery.SYNC, listener);
    }

    /** After the commit (never after a rollback). A failure is logged: the change is committed already. */
    public <T> void onCommitted(Class<T> type, String name, Delivery delivery, Consumer<EntityCommitted<T>> listener) {
        add(name, type, EntityCommitted.class, delivery, listener);
    }

    @SuppressWarnings("unchecked")
    private void add(String name, Class<?> type, Class<?> kind, Delivery delivery, Consumer<?> action) {
        listeners.add(new Listener(name, type, kind, delivery, (Consumer<Object>) action));
        matching.clear();
        LOG.log(System.Logger.Level.INFO, "Entity listener {0}: {1} of {2} ({3})", name, kind.getSimpleName(),
                type.getSimpleName(), delivery);
    }

    /** Called before the registrars run: a redeployment starts from nothing. */
    void reset(Executor asyncExecutor) {
        listeners.clear();
        matching.clear();
        executor = asyncExecutor;
    }

    // ---- use (EntityEvents) ----

    /** Whether a listener wants this kind of event for this entity class (or one of its superclasses). */
    public boolean wants(Class<?> entityClass, Class<?> kind) {
        return !matching(entityClass, kind).isEmpty();
    }

    /** The listeners of the event, in their registration order; those of EntityCommitted catch and log. */
    void fire(EntityEvent<?> event) {
        for (Listener l : matching(event.entity().getClass(), event.getClass())) {
            if (event instanceof EntityCommitted<?> committed) {
                Runnable run = () -> runAfterCommit(l, committed);
                if (l.delivery() == Delivery.ASYNC) executor.execute(run);
                else run.run();
            } else {
                l.action().accept(event);
            }
        }
    }

    private static void runAfterCommit(Listener l, EntityCommitted<?> event) {
        try {
            l.action().accept(event);
        } catch (RuntimeException e) {
            LOG.log(System.Logger.Level.ERROR, "Listener " + l.name() + " failed after commit on " + event.kind() + " "
                    + event.entity().getClass().getSimpleName(), e);
        }
    }

    private List<Listener> matching(Class<?> entityClass, Class<?> kind) {
        return matching.computeIfAbsent(new Key(entityClass, kind), k -> listeners.stream()
                .filter(l -> l.kind() == kind && l.type().isAssignableFrom(entityClass))
                .toList());
    }
}
