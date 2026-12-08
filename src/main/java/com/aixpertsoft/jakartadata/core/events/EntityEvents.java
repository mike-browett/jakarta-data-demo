package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.DataObject;
import com.aixpertsoft.jakartadata.core.events.EntityCommitted.Kind;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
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
 * Fires the entity events of the DAOs' writes, in plain JPA and JTA. An event is built only if a listener wants it
 * ({@link EntityListeners#wants}).
 *
 * <ul>
 * <li>{@link EntityCreated}, {@link EntityUpdated}, {@link EntityDeleted}: now, in the transaction; a listener's
 *     exception goes up to the DAO's caller, and the transaction rolls back.
 * <li>{@link EntityCommitted}: kept with the transaction (TransactionSynchronizationRegistry) and fired once it has
 *     committed; dropped if it rolls back. In memory: lost if the server stops before.
 * </ul>
 */
@ApplicationScoped
public class EntityEvents {

    private static final EntityListeners LISTENERS = EntityListeners.INSTANCE;
    private static final Object PENDING = EntityEvents.class.getName() + ".pending";

    @Resource
    TransactionSynchronizationRegistry transactions;

    /** Whether an update of this entity needs the values before (a listener of EntityUpdated or EntityCommitted). */
    public boolean wantsChanges(Object entity) {
        return LISTENERS.wants(entity.getClass(), EntityUpdated.class) || LISTENERS.wants(entity.getClass(), EntityCommitted.class);
    }

    public void created(Object entity) {
        if (LISTENERS.wants(entity.getClass(), EntityCreated.class)) LISTENERS.fire(new EntityCreated<>(entity));
        afterCommit(Kind.CREATED, entity, Changes.NONE);
    }

    public void updated(Object entity, Changes changes) {
        if (LISTENERS.wants(entity.getClass(), EntityUpdated.class)) LISTENERS.fire(new EntityUpdated<>(entity, changes));
        afterCommit(Kind.UPDATED, entity, changes);
    }

    public void deleted(Object entity) {
        if (LISTENERS.wants(entity.getClass(), EntityDeleted.class)) LISTENERS.fire(new EntityDeleted<>(entity));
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

    @SuppressWarnings("unchecked")
    private void afterCommit(Kind kind, Object entity, Changes changes) {
        if (!LISTENERS.wants(entity.getClass(), EntityCommitted.class)) return;
        EntityCommitted<Object> event = new EntityCommitted<>(kind, entity, changes);
        if (transactions == null || transactions.getTransactionKey() == null) {
            LISTENERS.fire(event);   // no transaction: committed already
            return;
        }
        List<EntityCommitted<?>> pending = (List<EntityCommitted<?>>) transactions.getResource(PENDING);
        if (pending == null) {
            List<EntityCommitted<?>> list = new ArrayList<>();
            transactions.putResource(PENDING, list);
            transactions.registerInterposedSynchronization(new Synchronization() {
                @Override
                public void beforeCompletion() {
                }

                @Override
                public void afterCompletion(int status) {
                    if (status == Status.STATUS_COMMITTED) list.forEach(LISTENERS::fire);
                }
            });
            pending = list;
        }
        pending.add(event);
    }
}
