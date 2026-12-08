package com.aixpertsoft.jakartadata.core;

import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.ws.rs.BadRequestException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Paging and sorting from the query string: {@code page} (from 1), {@code size} (1..100, default 20) and
 * {@code sort=name,-yearOfBirth} (attribute names, "-" for descending; a path through a reference, {@code spell.name}). The names are checked against a list: an
 * unknown one is a 400, not an error of the query. Plain JPA: setFirstResult/setMaxResults and a count query.
 */
public final class Paging {

    static final int DEFAULT_SIZE = 20;
    static final int MAX_SIZE = 100;

    private Paging() {
    }

    /** A page asked for: the number from 1, the size. */
    public record Request(long page, int size) {

        public int firstResult() {
            return (int) ((page - 1) * size);
        }
    }

    /** A page read: its items and the total of the query. */
    public record Result<R>(List<R> items, Request request, long total) {
    }

    /** One attribute of an order. */
    public record Sort(String attribute, boolean descending) {

        public static Sort asc(SingularAttribute<?, ?> attribute) {
            return new Sort(attribute.getName(), false);
        }

        public static Sort desc(SingularAttribute<?, ?> attribute) {
            return new Sort(attribute.getName(), true);
        }

        /** An attribute of a reference: {@code asc(WizardSpellBase_.spell, SpellBase_.name)} is spell.name. */
        public static Sort asc(SingularAttribute<?, ?> reference, SingularAttribute<?, ?> attribute) {
            return new Sort(reference.getName() + "." + attribute.getName(), false);
        }
    }

    public static Request request(Long page, Integer size) {
        long p = page == null ? 1 : page;
        int s = size == null ? DEFAULT_SIZE : size;
        if (p < 1) throw new BadRequestException("page starts at 1");
        if (s < 1 || s > MAX_SIZE) throw new BadRequestException("size is 1.." + MAX_SIZE);
        return new Request(p, s);
    }

    /** The order of the query string, then the default one, then the primary key: a page needs a total order. */
    public static List<Sort> order(String sort, Set<String> allowed, Sort... defaults) {
        List<Sort> sorts = new ArrayList<>();
        if (sort != null && !sort.isBlank()) {
            for (String part : sort.split(",")) {
                String name = part.trim();
                boolean desc = name.startsWith("-");
                if (desc) name = name.substring(1);
                if (!allowed.contains(name)) throw new BadRequestException("Cannot sort by " + name + ", only by " + allowed);
                sorts.add(new Sort(name, desc));
            }
        }
        sorts.addAll(List.of(defaults));
        sorts.add(Sort.asc(DataObject_.objNr));
        return sorts;
    }

    /** An order of a criteria query; a path through references ({@code spell.name}) joins them. */
    public static List<Order> orders(CriteriaBuilder cb, From<?, ?> root, List<Sort> sorts) {
        List<Order> orders = new ArrayList<>();
        for (Sort s : sorts) {
            Path<?> path = root;
            for (String name : s.attribute().split("\\.")) path = path.get(name);
            orders.add(s.descending() ? cb.desc(path) : cb.asc(path));
        }
        return orders;
    }

    /** A page of a query, with the total from its count query: two statements. */
    public static <R> Result<R> page(TypedQuery<R> query, TypedQuery<Long> count, Request request) {
        long total = count.getSingleResult();
        List<R> items = query.setFirstResult(request.firstResult()).setMaxResults(request.size()).getResultList();
        return new Result<>(items, request, total);
    }

    /** A page as JSON. */
    public static <E, T> PageDTO<T> dto(Result<E> result, Function<E, T> map) {
        Request r = result.request();
        long pages = (result.total() + r.size() - 1) / r.size();
        return new PageDTO<>(result.items().stream().map(map).toList(), r.page(), r.size(), result.total(), pages,
                r.page() < pages);
    }

    public record PageDTO<T>(List<T> items, long page, int size, Long totalElements, Long totalPages, boolean hasNext) {
    }
}
