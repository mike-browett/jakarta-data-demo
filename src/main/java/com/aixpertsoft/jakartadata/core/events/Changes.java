package com.aixpertsoft.jakartadata.core.events;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * What an update changed: attribute name to the value before and after. A reference to another entity is given by
 * its primary key (objNr), so that comparing and logging it loads nothing.
 */
public record Changes(Map<String, Change> map) {

    public static final Changes NONE = new Changes(Map.of());

    public record Change(Object before, Object after) {
    }

    public boolean changed(String attribute) {
        return map.containsKey(attribute);
    }

    public Object before(String attribute) {
        Change c = map.get(attribute);
        return c == null ? null : c.before();
    }

    public Object after(String attribute) {
        Change c = map.get(attribute);
        return c == null ? null : c.after();
    }

    /** These changes, then later ones of the same entity: the first value before, the last after. */
    public Changes then(Changes later) {
        Map<String, Change> merged = new LinkedHashMap<>(map);
        later.map().forEach((name, c) -> {
            Change first = map.get(name);
            Object before = first == null ? c.before() : first.before();
            if (Objects.equals(before, c.after())) merged.remove(name);
            else merged.put(name, new Change(before, c.after()));
        });
        return new Changes(Collections.unmodifiableMap(merged));
    }

    /** The attributes whose value differs between two snapshots of the same entity. */
    public static Changes between(Map<String, Object> before, Map<String, Object> after) {
        Map<String, Change> map = new LinkedHashMap<>();
        after.forEach((name, value) -> {
            Object old = before.get(name);
            if (!Objects.equals(old, value)) map.put(name, new Change(old, value));
        });
        return new Changes(Collections.unmodifiableMap(map));
    }
}
