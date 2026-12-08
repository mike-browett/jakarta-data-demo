package com.aixpertsoft.jakartadata.core;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** The relations of a page asked for: ?include=. */
public final class Rows {

    private Rows() {
    }


    /** ?include=spells as a set of names, checked against the relations a resource has. */
    public static Set<String> include(String include, Set<String> allowed) {
        if (include == null || include.isBlank()) return Set.of();
        Set<String> names = Arrays.stream(include.split(",")).map(String::trim).collect(Collectors.toSet());
        for (String name : names) {
            if (!allowed.contains(name)) throw new jakarta.ws.rs.BadRequestException("Cannot include " + name + ", only " + allowed);
        }
        return names;
    }
}
