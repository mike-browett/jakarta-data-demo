package com.aixpertsoft.jakartadata.core;

import com.aixpertsoft.jakartadata.core.events.Changes;
import com.aixpertsoft.jakartadata.core.events.EntityEvents;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * The DAO of an object, home grown, in plain JPA, on the container's (stateful) EntityManager: managed entities, lazy
 * loading, dirty checking, one persistence context per transaction. The queries are JPQL, named in the generated
 * XxxQueries (checked at compile time), or criteria for what is given at run time (the order of a page).
 *
 * <p>Before an insert or an update, the validators run ({@link EntityEvents#validate}): broken rules are a
 * {@link RuleViolation}. Every write flushes at once, then fires the entity events: {@code EntityCreated},
 * {@code EntityModified} (with what changed) and {@code EntityDeleted} in the transaction, their handlers' exceptions
 * from this call; the handlers after the commit get the changes once it has committed. Only writes made through the DAO fire events: a change of
 * a managed entity flushed by dirty checking alone does not. The hooks {@link #beforeInsert}, {@link #beforeUpdate}
 * and {@link #beforeDelete} are for what has to happen before the write (a "before" handler, a delete rule).
 *
 * <p>Transactional (REQUIRED): joins the caller's transaction, else makes its own.
 */
@Transactional
public abstract class Dao<T extends DataObject> {

    /** The container's EntityManager: the transaction's persistence context. */
    @PersistenceContext(unitName = "hogwarts")
    protected EntityManager em;

    @Inject
    protected EntityEvents events;

    private final Class<T> type;

    protected Dao(Class<T> type) {
        this.type = type;
    }

    /** By the API key. */
    public Optional<T> byId(UUID id) {
        return list((cb, root) -> cb.equal(root.get(DataObject_.id), id), List.of()).stream().findFirst();
    }

    /** By the API key, or 404. */
    public T find(UUID id) {
        return byId(id).orElseThrow(() -> new NotFound(type.getSimpleName(), id));
    }

    /** A page in the order given (the query string's, then the defaults, then the primary key). */
    public Paging.Result<T> page(Paging.Request request, List<Paging.Sort> order) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(type);
        Root<T> root = query.from(type);
        query.select(root).orderBy(orders(cb, root, order));
        CriteriaQuery<Long> count = cb.createQuery(Long.class);
        count.select(cb.count(count.from(type)));
        return Paging.page(em.createQuery(query), em.createQuery(count), request);
    }

    /** The objects matching a condition (none: all), in an order. A criteria query: for what is known at run time. */
    protected List<T> list(BiFunction<CriteriaBuilder, Root<T>, Predicate> where, List<Paging.Sort> order) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(type);
        Root<T> root = query.from(type);
        query.select(root).orderBy(orders(cb, root, order));
        if (where != null) query.where(where.apply(cb, root));
        return em.createQuery(query).getResultList();
    }

    public T insert(T entity) {
        beforeInsert(entity);
        events.validate(em, entity, true, Changes.NONE);
        em.persist(entity);
        em.flush();
        events.created(entity);
        return entity;
    }

    /** Many at once: one flush (the inserts are batched), then the events. */
    public List<T> insertAll(List<T> entities) {
        for (T entity : entities) {
            beforeInsert(entity);
            events.validate(em, entity, true, Changes.NONE);
            em.persist(entity);
        }
        em.flush();
        entities.forEach(events::created);
        return entities;
    }

    /**
     * Reads the object, checks the changeCount the client read (optimistic locking: a stale one is a 409), applies the
     * change to the managed entity and flushes: dirty checking writes what changed. The values before the change are
     * kept only if a validator or a handler wants them.
     */
    public T update(UUID id, long changeCount, Consumer<? super T> change) {
        T entity = find(id);
        if (entity.getChangeCount() != changeCount) {
            throw new Conflict("staleChangeCount", "Changed meanwhile by somebody else: read it again");
        }
        Map<String, Object> before = events.wantsChanges(entity) ? events.snapshot(em, entity) : null;
        change.accept(entity);
        beforeUpdate(entity);
        Changes changes = before == null ? Changes.NONE : Changes.between(before, events.snapshot(em, entity));
        events.validate(em, entity, false, changes);
        em.flush();
        events.modified(entity, changes);
        return entity;
    }

    public void delete(UUID id) {
        delete(find(id));
    }

    public void delete(T entity) {
        beforeDelete(entity);
        em.remove(entity);
        em.flush();
        events.deleted(entity);
    }

    /** Before the insert, before the validators: tidy up, set defaults. */
    protected void beforeInsert(T entity) {
    }

    /** Before the update is written (the change is applied), before the validators. */
    protected void beforeUpdate(T entity) {
    }

    /** Before the delete: the delete rules of the relations (restrict, cascade). */
    protected void beforeDelete(T entity) {
    }

    private static <T> List<Order> orders(CriteriaBuilder cb, Root<T> root, List<Paging.Sort> sorts) {
        return sorts.stream()
                .map(s -> s.descending() ? cb.desc(root.get(s.attribute())) : cb.asc(root.get(s.attribute())))
                .toList();
    }
}
