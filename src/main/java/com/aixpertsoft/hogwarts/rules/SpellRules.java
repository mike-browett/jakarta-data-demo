package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.jakartadata.core.RuleViolation;
import com.aixpertsoft.jakartadata.core.events.EntityListenerRegistrar;
import com.aixpertsoft.jakartadata.core.events.EntityListeners;

import jakarta.enterprise.context.ApplicationScoped;

/** The spells' rules as entity listeners. */
@ApplicationScoped
public class SpellRules implements EntityListenerRegistrar {

    @Override
    public void register(EntityListeners listeners) {
        listeners.onUpdated(Spell.class, "unforgivableIsForever", e -> {
            if (Boolean.TRUE.equals(e.changes().before("unforgivable")) && !e.entity().isUnforgivable()) {
                throw new RuleViolation("unforgivableIsForever", "Once unforgivable, always unforgivable (true to false)");
            }
        });
    }
}
