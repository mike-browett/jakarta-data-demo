package com.aixpertsoft.hogwarts.dao;

import com.aixpertsoft.hogwarts.dao.base.WizardSpellDaoBase;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.jakartadata.core.NotFound;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;

/** The DAO of the relation WizardSpell. Ours (generation gap): the generated part is {@link WizardSpellDaoBase}. */
@ApplicationScoped
public class WizardSpellDao extends WizardSpellDaoBase {

    /** A wizard learns a spell (an insert), or changes what it knows of it (an update of the link). */
    public WizardSpell learn(Wizard wizard, Spell spell, int level, boolean favourite, LocalDate acquiredOn) {
        WizardSpell existing = link(wizard.getId(), spell.getId()).orElse(null);
        if (existing != null) {
            return update(existing.getId(), existing.getChangeCount(), link -> set(link, level, favourite, acquiredOn));
        }
        WizardSpell link = new WizardSpell();
        link.setWizard(wizard);
        link.setSpell(spell);
        set(link, level, favourite, acquiredOn);
        return insert(link);
    }

    public void forget(Wizard wizard, Spell spell) {
        delete(link(wizard.getId(), spell.getId()).orElseThrow(() -> new NotFound("WizardSpell", spell.getId())));
    }

    private static void set(WizardSpell link, int level, boolean favourite, LocalDate acquiredOn) {
        link.setLevel(level);
        link.setFavourite(favourite);
        if (acquiredOn != null) link.setAcquiredOn(acquiredOn);
    }
}
