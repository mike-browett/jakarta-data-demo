package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.dao.views.dto.MemberRelationViewRow;
import com.aixpertsoft.hogwarts.dao.views.dto.WizardOverviewViewRow;
import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.base.WizardQueries;
import com.aixpertsoft.jakartadata.core.Dao;
import com.aixpertsoft.jakartadata.core.Paging;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * GENERATED (generation gap): the wizards' DAO (professors included), its queries (named in WizardQueries).
 * {@link com.aixpertsoft.hogwarts.dao.WizardDao WizardDao} is ours.
 */
public abstract class WizardDaoBase extends Dao<Wizard> {

    protected WizardDaoBase() {
        super(Wizard.class);
    }

    /** The relation HouseMembers for many houses in one query (no query per house). */
    public List<MemberRelationViewRow> membersOf(Collection<UUID> houseIds) {
        return em.createNamedQuery(WizardQueries.MEMBERS_OF, MemberRelationViewRow.class)
                .setParameter("houseIds", houseIds)
                .getResultList();
    }

    public long countMembers(UUID houseId) {
        return em.createNamedQuery(WizardQueries.COUNT_MEMBERS, Long.class)
                .setParameter("houseId", houseId)
                .getSingleResult();
    }

    /** A subclass: only rows of type PROFESSOR. Their house is loaded when used (lazy, batched). */
    public List<Professor> professorsBySubject(String subject) {
        return em.createNamedQuery(WizardQueries.PROFESSORS_BY_SUBJECT, Professor.class)
                .setParameter("subject", subject)
                .getResultList();
    }

    /** The view wizardOverview: wizards with their house's name; name is a "like" pattern. */
    public Paging.Result<WizardOverviewViewRow> wizardOverview(String name, Paging.Request request) {
        return Paging.page(
                em.createNamedQuery(WizardQueries.WIZARD_OVERVIEW, WizardOverviewViewRow.class).setParameter("name", name),
                em.createNamedQuery(WizardQueries.WIZARD_OVERVIEW_COUNT, Long.class).setParameter("name", name),
                request);
    }
}
