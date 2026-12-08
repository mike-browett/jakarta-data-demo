package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.entity.base.WizardSpellQueries;
import com.aixpertsoft.jakartadata.core.Dao;

import java.util.Optional;
import java.util.UUID;

/**
 * GENERATED (generation gap): the DAO of the relation WizardSpell (an entity: it has attributes), its queries (named
 * in WizardSpellQueries). {@link com.aixpertsoft.hogwarts.dao.WizardSpellDao WizardSpellDao} is ours.
 */
public abstract class WizardSpellDaoBase extends Dao<WizardSpell> {

    protected WizardSpellDaoBase() {
        super(WizardSpell.class);
    }

    public Optional<WizardSpell> link(UUID wizardId, UUID spellId) {
        return em.createNamedQuery(WizardSpellQueries.LINK, WizardSpell.class)
                .setParameter("wizardId", wizardId)
                .setParameter("spellId", spellId)
                .getResultStream().findFirst();
    }

    public long countFavourites(UUID wizardId) {
        return em.createNamedQuery(WizardSpellQueries.COUNT_FAVOURITES, Long.class)
                .setParameter("wizardId", wizardId)
                .getSingleResult();
    }
}
