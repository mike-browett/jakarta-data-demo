package com.aixpertsoft.hogwarts.dao;

import com.aixpertsoft.hogwarts.dao.base.SpellDaoBase;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.jakartadata.core.Conflict;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** The spells' DAO. Ours (generation gap): the generated part is {@link SpellDaoBase}. */
@ApplicationScoped
public class SpellDao extends SpellDaoBase {

    @Inject
    WizardSpellDao wizardSpells;

    /** WizardSpell's delete rule on the spell side is restrict: a spell somebody knows is not deleted. */
    @Override
    protected void beforeDelete(Spell spell) {
        long casters = wizardSpells.countCasters(spell.getId());
        if (casters > 0) throw new Conflict("spellIsKnown", casters + " wizard(s) know the spell");
    }
}
