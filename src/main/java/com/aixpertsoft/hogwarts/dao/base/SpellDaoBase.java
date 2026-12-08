package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.dao.views.dto.SpellBookViewRow;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity.base.SpellBase_;
import com.aixpertsoft.hogwarts.entity.base.SpellQueries;
import com.aixpertsoft.jakartadata.core.Dao;
import com.aixpertsoft.jakartadata.core.Paging;

import java.util.List;
import java.util.Optional;

/**
 * GENERATED (generation gap): the spells' DAO, its queries (named in SpellQueries). {@link com.aixpertsoft.hogwarts.dao.SpellDao
 * SpellDao} is ours.
 */
public abstract class SpellDaoBase extends Dao<Spell> {

    protected SpellDaoBase() {
        super(Spell.class);
    }

    /** The alternate key byIncantation. */
    public Optional<Spell> byIncantation(String incantation) {
        return em.createNamedQuery(SpellQueries.BY_INCANTATION, Spell.class)
                .setParameter("incantation", incantation)
                .getResultStream().findFirst();
    }

    /** A criterion and an order given at run time: a criteria query. */
    public List<Spell> byCategory(SpellCategory category, List<Paging.Sort> order) {
        return list((cb, spell) -> cb.equal(spell.get(SpellBase_.category), category), order);
    }

    /** A bulk update: one statement, no entity read, so no events. Returns how many rows changed. */
    public int makeHarder(SpellCategory category) {
        return em.createNamedQuery(SpellQueries.MAKE_HARDER)
                .setParameter("category", category)
                .executeUpdate();
    }

    /** The view spellBook; name is a "like" pattern on the name or the incantation. */
    public Paging.Result<SpellBookViewRow> spellBook(String name, Paging.Request request) {
        return Paging.page(
                em.createNamedQuery(SpellQueries.SPELL_BOOK, SpellBookViewRow.class).setParameter("name", name),
                em.createNamedQuery(SpellQueries.SPELL_BOOK_COUNT, Long.class).setParameter("name", name),
                request);
    }
}
