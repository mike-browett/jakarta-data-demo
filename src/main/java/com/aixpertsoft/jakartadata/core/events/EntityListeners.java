package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.DataObject;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * The validators and handlers of entity events: one registry per deployment (class loader), fed two ways, with the
 * same result:
 * <ul>
 * <li>annotations on methods of container beans ({@link Validate}, {@link OnCreated}, {@link OnModified},
 *     {@link OnDeleted}), found at start-up;
 * <li>code: a {@link ListenerRegistree}, or anything else, any time:
 * <pre>
 * listeners.on(WizardSpell.class).validate("maxFavourites", v -&gt; ...);
 * listeners.on(Wizard.class).modified("x", e -&gt; ...);                          // in the transaction
 * listeners.on(Wizard.class).afterCommitAsync().created("welcomeMail", list -&gt; ...);
 * </pre>
 * </ul>
 * {@link EntityEvents} fires them for the DAOs' writes, and builds an event only if somebody listens to it.
 */
public final class EntityListeners {

    private static final EntityListeners INSTANCE = new EntityListeners();

    private static final System.Logger LOG = System.getLogger(EntityListeners.class.getName());

    /** What a listener listens to: a validation before the write, or a write; ANY: every write (after the commit). */
    enum Kind { VALIDATE, CREATED, MODIFIED, DELETED, ANY }

    record Listener(String name, Class<?> type, Kind kind, Phase phase, int priority, long order,
                    Consumer<Object> action) {
    }

    private record Key(Class<?> type, Kind kind, Phase phase) {
    }

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Map<Key, List<Listener>> matching = new ConcurrentHashMap<>();
    private final AtomicLong order = new AtomicLong();
    private volatile Executor executor = Runnable::run;

    private EntityListeners() {
    }

    public static EntityListeners get() {
        return INSTANCE;
    }

    // ---- registration ----

    /** The listeners of an entity class and its subclasses (DataObject: all). */
    public <T extends DataObject> On<T> on(Class<T> type) {
        return new On<>(this, type, 0);
    }

    /** Registration for an entity class: validators, handlers in the transaction, {@link #afterCommit()} for later. */
    public static final class On<T> {

        private final EntityListeners registry;
        private final Class<T> type;
        private final int priority;

        private On(EntityListeners registry, Class<T> type, int priority) {
            this.registry = registry;
            this.type = type;
            this.priority = priority;
        }

        /** The order among the listeners of the same event: the lowest first (default 0), then as registered. */
        public On<T> priority(int priority) {
            return new On<>(registry, type, priority);
        }

        /** Before an insert or a modification is written: reports broken rules ({@link Validation#reject}). */
        public void validate(String name, Consumer<Validation<T>> validator) {
            registry.add(name, type, Kind.VALIDATE, Phase.IN_TRANSACTION, priority, validator);
        }

        /** After the insert, in the transaction: throw to refuse. */
        public void created(String name, Consumer<EntityCreated<T>> handler) {
            registry.add(name, type, Kind.CREATED, Phase.IN_TRANSACTION, priority, handler);
        }

        /** After the update, in the transaction, with what changed: throw to refuse. */
        public void modified(String name, Consumer<EntityModified<T>> handler) {
            registry.add(name, type, Kind.MODIFIED, Phase.IN_TRANSACTION, priority, handler);
        }

        /** After the delete, in the transaction: throw to refuse. */
        public void deleted(String name, Consumer<EntityDeleted<T>> handler) {
            registry.add(name, type, Kind.DELETED, Phase.IN_TRANSACTION, priority, handler);
        }

        /** After the commit, in the committing thread. */
        public AfterCommit<T> afterCommit() {
            return new AfterCommit<>(this, Phase.AFTER_COMMIT);
        }

        /** After the commit, in the managed executor. */
        public AfterCommit<T> afterCommitAsync() {
            return new AfterCommit<>(this, Phase.AFTER_COMMIT_ASYNC);
        }
    }

    /** Handlers after the commit: once per transaction, with its changes ({@link Committed}), never after a rollback. */
    public static final class AfterCommit<T> {

        private final On<T> on;
        private final Phase phase;

        private AfterCommit(On<T> on, Phase phase) {
            this.on = on;
            this.phase = phase;
        }

        public void created(String name, Consumer<List<Committed<T>>> handler) {
            on.registry.add(name, on.type, Kind.CREATED, phase, on.priority, handler);
        }

        public void modified(String name, Consumer<List<Committed<T>>> handler) {
            on.registry.add(name, on.type, Kind.MODIFIED, phase, on.priority, handler);
        }

        public void deleted(String name, Consumer<List<Committed<T>>> handler) {
            on.registry.add(name, on.type, Kind.DELETED, phase, on.priority, handler);
        }

        /** Every write: creations, modifications and deletions together, in their order. */
        public void any(String name, Consumer<List<Committed<T>>> handler) {
            on.registry.add(name, on.type, Kind.ANY, phase, on.priority, handler);
        }
    }

    @SuppressWarnings("unchecked")
    void add(String name, Class<?> type, Kind kind, Phase phase, int priority, Consumer<?> action) {
        listeners.add(new Listener(name, type, kind, phase, priority, order.incrementAndGet(), (Consumer<Object>) action));
        matching.clear();
        LOG.log(System.Logger.Level.INFO, "Entity listener {0}: {1} of {2} ({3})", name, kind, type.getSimpleName(), phase);
    }

    /** The executor of the phase AFTER_COMMIT_ASYNC: the container's, set at start-up. */
    void executor(Executor asyncExecutor) {
        executor = asyncExecutor;
    }

    // ---- use (EntityEvents) ----

    /** Whether somebody listens to this kind of event of this entity class (or of a superclass), in any phase. */
    boolean wants(Class<?> entityClass, Kind kind) {
        for (Phase phase : Phase.values()) {
            if (!matching(entityClass, kind, phase).isEmpty()) return true;
        }
        return false;
    }

    /** The listeners of an event in a phase, in their order (cached). */
    List<Listener> matching(Class<?> entityClass, Kind kind, Phase phase) {
        return matching.computeIfAbsent(new Key(entityClass, kind, phase), k -> listeners.stream()
                .filter(l -> l.phase() == phase && l.type().isAssignableFrom(entityClass))
                .filter(l -> l.kind() == kind || l.kind() == Kind.ANY && kind != Kind.VALIDATE)
                .sorted(Comparator.comparingInt(Listener::priority).thenComparingLong(Listener::order))
                .toList());
    }

    /** A handler after the commit, with the changes of the transaction; a failure is logged (committed already). */
    void deliver(Listener l, List<Committed<?>> changes) {
        Runnable run = () -> {
            try {
                l.action().accept(changes);
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.ERROR, "Listener " + l.name() + " failed after the commit of "
                        + changes.size() + " change(s)", e);
            }
        };
        if (l.phase() == Phase.AFTER_COMMIT_ASYNC) executor.execute(run);
        else run.run();
    }
}
