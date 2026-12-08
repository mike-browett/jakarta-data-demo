package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.RuleViolation;

import java.util.List;

/**
 * What a validator gets: the entity before it is written, whether it is new, what a modification changes (before and
 * after), and where to put the violations. All the validators of the entity run; if a rule is broken, the write is
 * refused with all the violations (422) and the transaction rolls back.
 *
 * <p>The validators' queries see the database before this write: the entity is not flushed meanwhile.
 */
public final class Validation<T> {

    private final T entity;
    private final boolean created;
    private final Changes changes;
    private final List<RuleViolation.Violation> violations;

    Validation(T entity, boolean created, Changes changes, List<RuleViolation.Violation> violations) {
        this.entity = entity;
        this.created = created;
        this.changes = changes;
        this.violations = violations;
    }

    public T entity() {
        return entity;
    }

    /** A new entity (an insert), else a modification. */
    public boolean created() {
        return created;
    }

    /** What a modification changes; none for a new entity. */
    public Changes changes() {
        return changes;
    }

    /** Whether the attribute gets a value now: every attribute of a new entity, the changed ones of a modification. */
    public boolean newOrChanged(String attribute) {
        return created || changes.changed(attribute);
    }

    /** A broken rule: the write will be refused. */
    public void reject(String code, String message) {
        violations.add(new RuleViolation.Violation(code, message));
    }
}
