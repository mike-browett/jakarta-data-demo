package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQuery;

/**
 * GENERATED: the queries of a spell and of the views it is the first entity of, JPQL, named. Run
 * by SpellDaoBase through the name constants below.
 *
 * <p>A {@code @MappedSuperclass} with no attribute, between {@code SpellBase} and {@code DataObject}, only because JPA
 * reads {@code @NamedQuery} on an entity or a mapped superclass. Hibernate's annotation processor checks the queries
 * at compile time (a mistake fails the build: -Werror).
 */
@MappedSuperclass
@NamedQuery(name = SpellQueries.BY_INCANTATION,
        query = "select s from Spell s where s.incantation = :incantation")
@NamedQuery(name = SpellQueries.MAKE_HARDER,
        query = "update Spell s set s.difficulty = s.difficulty + 1 where s.category = :category and"
                + " s.difficulty < 5")
@NamedQuery(name = SpellQueries.SPELL_BOOK,
        query = "select new com.aixpertsoft.hogwarts.dao.views.dto.SpellBookViewRow(s.id, s.name, s.incantation,"
                + " s.category, s.unforgivable, s.difficulty) from Spell s where lower(s.name) like lower(:name)"
                + " or lower(s.incantation) like lower(:name) order by s.name, s.id")
@NamedQuery(name = SpellQueries.SPELL_BOOK_COUNT,
        query = "select count(s) from Spell s where lower(s.name) like lower(:name) or lower(s.incantation) like"
                + " lower(:name)")
public abstract class SpellQueries extends DataObject {

    public static final String BY_INCANTATION = "Spell.byIncantation";
    public static final String MAKE_HARDER = "Spell.makeHarder";
    public static final String SPELL_BOOK = "view.spellBook";
    public static final String SPELL_BOOK_COUNT = "view.spellBook.count";
}
