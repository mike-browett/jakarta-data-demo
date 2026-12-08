package com.aixpertsoft.hogwarts.dao.views;

import com.aixpertsoft.hogwarts.dao.views.dto.HouseRosterViewRow;
import com.aixpertsoft.hogwarts.dao.views.dto.SpellBookViewRow;
import com.aixpertsoft.hogwarts.dao.views.dto.WizardOverviewViewRow;
import com.aixpertsoft.hogwarts.entity.base.HouseBase_;
import com.aixpertsoft.hogwarts.entity.base.SpellBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardBase_;
import com.aixpertsoft.jakartadata.core.Paging;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * The views: read only, no entity of their own. Their queries (JPQL, {@code select new} a record) are named on the
 * base class of the view's first entity; a paged view has a count query beside it.
 */
@ApplicationScoped
@Transactional
public class ViewsDao {

    @PersistenceContext(unitName = "hogwarts")
    EntityManager em;

    public Paging.Result<WizardOverviewViewRow> wizardOverview(String name, Paging.Request request) {
        return Paging.page(
                em.createNamedQuery(WizardBase_.QUERY_VIEW_WIZARD_OVERVIEW, WizardOverviewViewRow.class).setParameter("name", name),
                em.createNamedQuery(WizardBase_.QUERY_VIEW_WIZARD_OVERVIEW_COUNT, Long.class).setParameter("name", name),
                request);
    }

    public Paging.Result<SpellBookViewRow> spellBook(String name, Paging.Request request) {
        return Paging.page(
                em.createNamedQuery(SpellBase_.QUERY_VIEW_SPELL_BOOK, SpellBookViewRow.class).setParameter("name", name),
                em.createNamedQuery(SpellBase_.QUERY_VIEW_SPELL_BOOK_COUNT, Long.class).setParameter("name", name),
                request);
    }

    public List<HouseRosterViewRow> houseRoster() {
        return em.createNamedQuery(HouseBase_.QUERY_VIEW_HOUSE_ROSTER, HouseRosterViewRow.class).getResultList();
    }
}
