package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.DataObject;
import com.aixpertsoft.jakartadata.core.RuleViolation;
import com.aixpertsoft.jakartadata.core.events.EntityListeners.Kind;
import com.aixpertsoft.jakartadata.core.events.EntityListeners.Listener;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceUnitUtil;
import jakarta.persistence.metamodel.Attribute;
import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;

import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the validators and fires the entity events of the DAOs' writes, in plain JPA and JTA, for the listeners of
 * {@link EntityListeners}: an event is built only if somebody listens to it.
 *
 * <ul>
 * <li>Validators: before the write; all of them run, then the violations, if any, are thrown together.
 * <li>{@link EntityCreated}, {@link EntityModified}, {@link EntityDeleted}: right after the write, in the transaction.
 * <li>After the commit: the changes are kept with the transaction (TransactionSynchronizationRegistry), one per entity
 *     and handler, and each handler gets its list once the transaction has committed; dropped if it rolls back. In
 *     memory: lost if the server stops before.
 * </ul>
 */
@ApplicationScoped
public class EntityEvents {

    private static final EntityListeners LISTENERS = EntityListeners.get();
    private static final Object PENDING = EntityEvents.class.getName() + ".pending";

    @Resource
    TransactionSynchronizationRegistry transactions;

    /** Whether a modification of this entity needs the values before: a validator, or a handler of modifications. */
    public boolean wantsChanges(Object entity) {
        return LISTENERS.wants(entity.getClass(), Kind.VALIDATE) || LISTENERS.wants(entity.getClass(), Kind.MODIFIED);
    }

    /**
     * Runs the validators of the entity before it is written. Their queries see the database before this write: the
     * flush mode is COMMIT meanwhile, so that a query does not flush the entity first.
     */
    public void validate(EntityManager em, Object entity, boolean created, Changes changes) {
        List<Listener> validators = LISTENERS.matching(entity.getClass(), Kind.VALIDATE, Phase.IN_TRANSACTION);
        if (validators.isEmpty()) return;
        List<RuleViolation.Violation> violations = new ArrayList<>();
        Validation<Object> validation = new Validation<>(entity, created, changes, violations);
        FlushModeType flushMode = em.getFlushMode();
        em.setFlushMode(FlushModeType.COMMIT);
        try {
            for (Listener validator : validators) validator.action().accept(validation);
        } finally {
            em.setFlushMode(flushMode);
        }
        if (!violations.isEmpty()) throw new RuleViolation(violations);
    }

    public void created(DataObject entity) {
        List<Listener> now = LISTENERS.matching(entity.getClass(), Kind.CREATED, Phase.IN_TRANSACTION);
        if (!now.isEmpty()) {
            EntityCreated<DataObject> event = new EntityCreated<>(entity);
            now.forEach(l -> l.action().accept(event));
        }
        afterCommit(Kind.CREATED, entity, Changes.NONE);
    }

    public void modified(DataObject entity, Changes changes) {
        List<Listener> now = LISTENERS.matching(entity.getClass(), Kind.MODIFIED, Phase.IN_TRANSACTION);
        if (!now.isEmpty()) {
            EntityModified<DataObject> event = new EntityModified<>(entity, changes);
            now.forEach(l -> l.action().accept(event));
        }
        afterCommit(Kind.MODIFIED, entity, changes);
    }

    public void deleted(DataObject entity) {
        List<Listener> now = LISTENERS.matching(entity.getClass(), Kind.DELETED, Phase.IN_TRANSACTION);
        if (!now.isEmpty()) {
            EntityDeleted<DataObject> event = new EntityDeleted<>(entity);
            now.forEach(l -> l.action().accept(event));
        }
        afterCommit(Kind.DELETED, entity, Changes.NONE);
    }

    /**
     * The values of an entity's attributes, read through the JPA metamodel; another entity as its primary key, a
     * collection left out. The standard attributes of DataObject (version, timestamps) are left out too: they change
     * at every update.
     */
    public Map<String, Object> snapshot(EntityManager em, Object entity) {
        PersistenceUnitUtil util = em.getEntityManagerFactory().getPersistenceUnitUtil();
        Map<String, Object> values = new LinkedHashMap<>();
        for (Attribute<?, ?> attribute : em.getMetamodel().entity(entity.getClass()).getAttributes()) {
            if (attribute.isCollection() || attribute.getDeclaringType().getJavaType() == DataObject.class) continue;
            Object value = read(attribute.getJavaMember(), entity);
            values.put(attribute.getName(), value instanceof DataObject ? util.getIdentifier(value) : value);
        }
        return values;
    }

    private static Object read(Member member, Object entity) {
        try {
            if (member instanceof Field field) {
                field.setAccessible(true);
                return field.get(entity);
            }
            Method getter = (Method) member;
            getter.setAccessible(true);
            return getter.invoke(entity);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + member, e);
        }
    }

    /** Keeps the change for the handlers after the commit, if there are any. */
    private void afterCommit(Kind kind, DataObject entity, Changes changes) {
        List<Listener> later = new ArrayList<>(LISTENERS.matching(entity.getClass(), kind, Phase.AFTER_COMMIT));
        later.addAll(LISTENERS.matching(entity.getClass(), kind, Phase.AFTER_COMMIT_ASYNC));
        if (later.isEmpty()) return;
        Committed<Object> change = new Committed<>(Committed.Kind.valueOf(kind.name()), entity.getClass(), entity.getId(), changes);
        if (transactions == null || transactions.getTransactionKey() == null) {
            Pending now = new Pending();   // no transaction: committed already
            now.add(later, change);
            now.afterCompletion(Status.STATUS_COMMITTED);
            return;
        }
        Pending pending = (Pending) transactions.getResource(PENDING);
        if (pending == null) {
            pending = new Pending();
            transactions.putResource(PENDING, pending);
            transactions.registerInterposedSynchronization(pending);
        }
        pending.add(later, change);
    }

    /** The changes of a transaction, per handler after the commit: one per entity, its modifications merged. */
    private static final class Pending implements Synchronization {

        private final Map<Listener, Map<String, Committed<Object>>> changes = new LinkedHashMap<>();

        void add(List<Listener> listeners, Committed<Object> change) {
            for (Listener l : listeners) {
                changes.computeIfAbsent(l, k -> new LinkedHashMap<>())
                        .merge(change.kind() + " " + change.id(), change, Committed::then);
            }
        }

        @Override
        public void beforeCompletion() {
        }

        @Override
        public void afterCompletion(int status) {
            if (status != Status.STATUS_COMMITTED) return;
            changes.forEach((l, byEntity) -> LISTENERS.deliver(l, List.copyOf(byEntity.values())));
        }
    }
}
