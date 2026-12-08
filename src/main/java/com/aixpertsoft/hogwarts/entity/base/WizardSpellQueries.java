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
@NamedQuery(name = WizardSpellQueries.COUNT_FAVOURITES,
        query = "select count(ws) from WizardSpell ws where ws.wizard.id = :wizardId and ws.favourite = true")
public abstract class WizardSpellQueries extends DataObject {

    public static final String LINK = "WizardSpell.link";
    public static final String COUNT_FAVOURITES = "WizardSpell.countFavourites";
}
