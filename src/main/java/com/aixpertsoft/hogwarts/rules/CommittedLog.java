package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.jakartadata.core.DataObject;
import com.aixpertsoft.jakartadata.core.events.EntityCommitted;
import com.aixpertsoft.jakartadata.core.events.EntityListenerRegistrar;
import com.aixpertsoft.jakartadata.core.events.EntityListeners;
import com.aixpertsoft.jakartadata.core.events.EntityListeners.Delivery;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The last committed changes of every object, in memory, for GET /api/committed: shows that a listener of
 * EntityCommitted sees what committed, and nothing of what rolled back. Synchronous: in the committing thread.
 */
@ApplicationScoped
public class CommittedLog implements EntityListenerRegistrar {

    private static final int SIZE = 200;

    /** A committed change as JSON: references to other objects by their primary key. */
    public record Entry(Instant at, String kind, String object, UUID id, Map<String, Map<String, Object>> changes) {
    }

    private final Deque<Entry> entries = new ArrayDeque<>();

    @Override
    public void register(EntityListeners listeners) {
        listeners.onCommitted(DataObject.class, "committedLog", Delivery.SYNC, this::add);
    }

    private synchronized void add(EntityCommitted<DataObject> e) {
        Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
        e.changes().map().forEach((name, c) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("before", c.before());
            m.put("after", c.after());
            changes.put(name, m);
        });
        entries.addFirst(new Entry(Instant.now(), e.kind().name(), e.entity().getClass().getSimpleName(), e.entity().getId(), changes));
        while (entries.size() > SIZE) entries.removeLast();
    }

    /** The newest first, of one object (or all), of one id (or all). */
    public synchronized List<Entry> entries(String object, UUID id) {
        return entries.stream()
                .filter(e -> object == null || e.object().equals(object))
                .filter(e -> id == null || e.id().equals(id))
                .toList();
    }
}
