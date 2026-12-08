package com.aixpertsoft.hogwarts.rest;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** The rows of a relation, read for a whole page of parents in one query, grouped by parent. */
final class Rows {

    private Rows() {
    }

    static <R> Map<UUID, List<R>> byParent(Collection<R> rows, Function<R, UUID> parent) {
        return rows.stream().collect(Collectors.groupingBy(parent, LinkedHashMap::new, Collectors.toList()));
    }

    /** ?include=owls,spells as a set of names, checked against the relations a resource has. */
    static Set<String> include(String include, Set<String> allowed) {
        if (include == null || include.isBlank()) return Set.of();
        Set<String> names = Arrays.stream(include.split(",")).map(String::trim).collect(Collectors.toSet());
        for (String name : names) {
            if (!allowed.contains(name)) throw new jakarta.ws.rs.BadRequestException("Cannot include " + name + ", only " + allowed);
        }
        return names;
    }

    static long changeCount(Long changeCount) {
        if (changeCount == null) throw new jakarta.ws.rs.BadRequestException("changeCount is required for an update (optimistic locking)");
        return changeCount;
    }
}
