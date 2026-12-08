package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.jakartadata.core.events.EntityListeners;
import com.aixpertsoft.jakartadata.core.events.ListenerRegistree;

import jakarta.enterprise.context.ApplicationScoped;

/** The spells' rules, registered in code. */
@ApplicationScoped
public class SpellRules implements ListenerRegistree {

    @Override
    public void register(EntityListeners listeners) {
        listeners.on(Spell.class).validate("unforgivableIsForever", v -> {
            if (Boolean.TRUE.equals(v.changes().before("unforgivable")) && !v.entity().isUnforgivable()) {
                v.reject("unforgivableIsForever", "Once unforgivable, always unforgivable (true to false)");
            }
        });
    }
}
