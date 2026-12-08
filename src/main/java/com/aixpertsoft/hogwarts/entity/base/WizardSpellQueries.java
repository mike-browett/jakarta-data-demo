package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQuery;

/**
 * GENERATED: the queries of the relation WizardSpell and of the views it is the first entity of, JPQL, named. Run
 * by WizardSpellDaoBase through the name constants below.
 *
 * <p>A {@code @MappedSuperclass} with no attribute, between {@code WizardSpellBase} and {@code DataObject}, only because JPA
 * reads {@code @NamedQuery} on an entity or a mapped superclass. Hibernate's annotation processor checks the queries
 * at compile time (a mistake fails the build: -Werror).
 */
@MappedSuperclass
@NamedQuery(name = WizardSpellQueries.LINK,
        query = "select ws from WizardSpell ws where ws.wizard.id = :wizardId and ws.spell.id = :spellId")
@NamedQuery(name = WizardSpellQueries.LINKS_OF,
        query = "select ws from WizardSpell ws where ws.wizard.id = :wizardId")
@NamedQuery(name = WizardSpellQueries.KNOWN_BY,
        query = "select new com.aixpertsoft.hogwarts.dao.views.dto.KnownSpellRelationViewRow(ws.wizard.id, s.id,"
                + " s.name, s.category, ws.level, ws.favourite, ws.acquiredOn) from WizardSpell ws join ws.spell s"
                + " where ws.wizard.id in :wizardIds order by ws.wizard.id, ws.favourite desc, ws.level desc,"
                + " s.name")
@NamedQuery(name = WizardSpellQueries.CASTERS_OF,
        query = "select new com.aixpertsoft.hogwarts.dao.views.dto.CasterRelationViewRow(ws.spell.id, w.id,"
                + " w.name, ws.level, ws.favourite, ws.acquiredOn) from WizardSpell ws join ws.wizard w where"
                + " ws.spell.id in :spellIds order by ws.spell.id, ws.level desc, w.name")
@NamedQuery(name = WizardSpellQueries.COUNT_CASTERS,
        query = "select count(ws) from WizardSpell ws where ws.spell.id = :spellId")
@NamedQuery(name = WizardSpellQueries.COUNT_FAVOURITES,
        query = "select count(ws) from WizardSpell ws where ws.wizard.id = :wizardId and ws.favourite = true")
public abstract class WizardSpellQueries extends DataObject {

    public static final String LINK = "WizardSpell.link";
    public static final String LINKS_OF = "WizardSpell.linksOf";
    public static final String KNOWN_BY = "WizardSpell.knownBy";
    public static final String CASTERS_OF = "WizardSpell.castersOf";
    public static final String COUNT_CASTERS = "WizardSpell.countCasters";
    public static final String COUNT_FAVOURITES = "WizardSpell.countFavourites";
}
