package com.aixpertsoft.jakartadata.core;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reads the relations described by a {@link Relation}, in criteria queries built from the metamodel: one
 * implementation for all of them, both directions, M:N and 1:N. The query starts at the link (or the child) and fetches
 * the target with it; the order may name the link's attributes and the target's ({@code -favourite,spell.name}).
 */
@ApplicationScoped
@Transactional
public class RelationDao {

    @PersistenceContext(unitName = "hogwarts")
    EntityManager em;

    /**
     * The links of many owners, by owner (by their API key), in one query: for the relations of a page of objects
     * (?include=). An owner without links is not in the map.
     */
    public <L extends DataObject, O extends DataObject, T extends DataObject> Map<UUID, List<L>> of(
            Relation<L, O, T> relation, Collection<UUID> ownerIds, List<Paging.Sort> order) {
        if (ownerIds.isEmpty()) return Map.of();
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<L> link = query.from(relation.link());
        if (relation.target() != null) link.fetch(relation.target());
        Path<UUID> owner = link.get(relation.owner()).get(DataObject_.id);
        query.multiselect(owner, link).where(owner.in(ownerIds)).orderBy(Paging.orders(cb, link, order));
        Map<UUID, List<L>> byOwner = new LinkedHashMap<>();
        for (Tuple row : em.createQuery(query).getResultList()) {
            byOwner.computeIfAbsent(row.get(0, UUID.class), k -> new ArrayList<>()).add(row.get(1, relation.link()));
        }
        return byOwner;
    }

    /** The links of one owner. */
    public <L extends DataObject, O extends DataObject, T extends DataObject> List<L> list(
            Relation<L, O, T> relation, UUID ownerId, List<Paging.Sort> order) {
        return of(relation, List.of(ownerId), order).getOrDefault(ownerId, List.of());
    }

    /** A page of the links of one owner, with the total: two statements. */
    public <L extends DataObject, O extends DataObject, T extends DataObject> Paging.Result<L> page(
            Relation<L, O, T> relation, UUID ownerId, Paging.Request request, List<Paging.Sort> order) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<L> query = cb.createQuery(relation.link());
        Root<L> link = query.from(relation.link());
        if (relation.target() != null) link.fetch(relation.target());
        query.select(link)
                .where(cb.equal(link.get(relation.owner()).get(DataObject_.id), ownerId))
                .orderBy(Paging.orders(cb, link, order));
        return Paging.page(em.createQuery(query), em.createQuery(countQuery(cb, relation, ownerId)), request);
    }

    /** How many links one owner has (for a delete rule restrict). */
    public <L extends DataObject, O extends DataObject, T extends DataObject> long count(
            Relation<L, O, T> relation, UUID ownerId) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        return em.createQuery(countQuery(cb, relation, ownerId)).getSingleResult();
    }

    private static <L extends DataObject, O extends DataObject, T extends DataObject> CriteriaQuery<Long> countQuery(
            CriteriaBuilder cb, Relation<L, O, T> relation, UUID ownerId) {
        CriteriaQuery<Long> count = cb.createQuery(Long.class);
        Root<L> link = count.from(relation.link());
        return count.select(cb.count(link)).where(cb.equal(link.get(relation.owner()).get(DataObject_.id), ownerId));
    }
}
