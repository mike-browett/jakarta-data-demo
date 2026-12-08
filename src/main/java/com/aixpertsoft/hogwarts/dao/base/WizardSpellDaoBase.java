package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.dao.views.dto.CasterRelationViewRow;
import com.aixpertsoft.hogwarts.dao.views.dto.KnownSpellRelationViewRow;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.entity.base.WizardSpellBase_;
import com.aixpertsoft.jakartadata.core.Dao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * GENERATED (generation gap): the DAO of the relation WizardSpell (an entity: it has attributes), its queries (named
 * on WizardSpellBase). {@link com.aixpertsoft.hogwarts.dao.WizardSpellDao WizardSpellDao} is ours.
 */
public abstract class WizardSpellDaoBase extends Dao<WizardSpell> {

    protected WizardSpellDaoBase() {
        super(WizardSpell.class);
    }

    public Optional<WizardSpell> link(UUID wizardId, UUID spellId) {
        return em.createNamedQuery(WizardSpellBase_.QUERY_WIZARD_SPELL_LINK, WizardSpell.class)
                .setParameter("wizardId", wizardId)
                .setParameter("spellId", spellId)
                .getResultStream().findFirst();
    }

    /** A wizard's links, as entities: deleted one by one, so that their listeners run. */
    public List<WizardSpell> linksOf(UUID wizardId) {
        return em.createNamedQuery(WizardSpellBase_.QUERY_WIZARD_SPELL_LINKS_OF, WizardSpell.class)
                .setParameter("wizardId", wizardId)
                .getResultList();
    }

    /** The spells of many wizards in one query. */
    public List<KnownSpellRelationViewRow> knownBy(Collection<UUID> wizardIds) {
        return em.createNamedQuery(WizardSpellBase_.QUERY_WIZARD_SPELL_KNOWN_BY, KnownSpellRelationViewRow.class)
                .setParameter("wizardIds", wizardIds)
                .getResultList();
    }

    /** The casters of many spells in one query. */
    public List<CasterRelationViewRow> castersOf(Collection<UUID> spellIds) {
        return em.createNamedQuery(WizardSpellBase_.QUERY_WIZARD_SPELL_CASTERS_OF, CasterRelationViewRow.class)
                .setParameter("spellIds", spellIds)
                .getResultList();
    }

    public long countCasters(UUID spellId) {
        return em.createNamedQuery(WizardSpellBase_.QUERY_WIZARD_SPELL_COUNT_CASTERS, Long.class)
                .setParameter("spellId", spellId)
                .getSingleResult();
    }

    public long countFavourites(UUID wizardId) {
        return em.createNamedQuery(WizardSpellBase_.QUERY_WIZARD_SPELL_COUNT_FAVOURITES, Long.class)
                .setParameter("wizardId", wizardId)
                .getSingleResult();
    }
}
