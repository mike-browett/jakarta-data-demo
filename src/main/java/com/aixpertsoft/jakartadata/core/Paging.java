package com.aixpertsoft.jakartadata.core;

import jakarta.data.Order;
import jakarta.data.Sort;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.ws.rs.BadRequestException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Paging and sorting from the query string: {@code page} (from 1), {@code size} (1..100, default 20) and
 * {@code sort=name,-yearOfBirth} (attribute names, "-" for descending). The names are checked against a list: an
 * unknown one is a 400, not an error of the query.
 */
public final class Paging {

    static final int DEFAULT_SIZE = 20;
    static final int MAX_SIZE = 100;

    private Paging() {
    }

    public static PageRequest request(Long page, Integer size) {
        long p = page == null ? 1 : page;
        int s = size == null ? DEFAULT_SIZE : size;
        if (p < 1) throw new BadRequestException("page starts at 1");
        if (s < 1 || s > MAX_SIZE) throw new BadRequestException("size is 1.." + MAX_SIZE);
        return PageRequest.ofPage(p, s, true);
    }

    /** The order of the query string, then the default one, then the primary key: a page needs a total order. */
    @SafeVarargs
    public static <T> Order<T> order(String sort, Set<String> allowed, Sort<? super T>... defaults) {
        List<Sort<? super T>> sorts = new ArrayList<>();
        if (sort != null && !sort.isBlank()) {
            for (String part : sort.split(",")) {
                String name = part.trim();
                boolean desc = name.startsWith("-");
                if (desc) name = name.substring(1);
                if (!allowed.contains(name)) throw new BadRequestException("Cannot sort by " + name + ", only by " + allowed);
                sorts.add(desc ? Sort.desc(name) : Sort.asc(name));
            }
        }
        sorts.addAll(List.of(defaults));
        sorts.add(Sort.asc("objNr"));
        return Order.by(sorts);
    }

    /** A page as JSON. */
    public static <E, T> PageDTO<T> dto(Page<E> page, Function<E, T> map) {
        PageRequest r = page.pageRequest();
        return new PageDTO<>(page.content().stream().map(map).toList(), r.page(), r.size(),
                page.hasTotals() ? page.totalElements() : null, page.hasTotals() ? page.totalPages() : null, page.hasNext());
    }

    public record PageDTO<T>(List<T> items, long page, int size, Long totalElements, Long totalPages, boolean hasNext) {
    }
}
