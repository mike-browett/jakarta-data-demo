package com.aixpertsoft.hogwarts.service;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.repository.entity.SpellRepository;
import com.aixpertsoft.hogwarts.repository.entity.WizardSpellRepository;
import com.aixpertsoft.jakartadata.core.Conflict;
import com.aixpertsoft.jakartadata.core.NotFound;
import com.aixpertsoft.jakartadata.core.RuleViolation;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.UUID;

/** The spells' behaviour: the validation unforgivableIsForever and the delete rule restrict of WizardSpell. */
@RequestScoped
@Transactional
public class SpellService {

    @Inject
    SpellRepository spells;

    @Inject
    WizardSpellRepository wizardSpells;

    public Spell find(UUID id) {
        return spells.byId(id).orElseThrow(() -> new NotFound("Spell", id));
    }

    public Spell create(Spell spell) {
        return spells.insert(spell);
    }

    public Spell update(UUID id, long changeCount, java.util.function.Consumer<Spell> change) {
        Spell spell = find(id);
        boolean wasUnforgivable = spell.isUnforgivable();
        spell.setChangeCount(changeCount);
        change.accept(spell);
        if (wasUnforgivable && !spell.isUnforgivable()) {
            throw new RuleViolation("unforgivableIsForever", "Once unforgivable, always unforgivable (true to false)");
        }
        return spells.update(spell);
    }

    /** WizardSpell's delete rule on the spell side is restrict: a spell somebody knows is not deleted. */
    public void delete(UUID id) {
        long casters = wizardSpells.countCasters(id);
        if (casters > 0) throw new Conflict("spellIsKnown", casters + " wizard(s) know the spell");
        if (spells.removeById(id) == 0) throw new NotFound("Spell", id);
    }
}
