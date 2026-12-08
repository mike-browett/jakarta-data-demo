package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQuery;

/**
 * GENERATED: the queries of a wizard (professors included) and of the views it is the first entity of, JPQL, named. Run
 * by WizardDaoBase through the name constants below.
 *
 * <p>A {@code @MappedSuperclass} with no attribute, between {@code WizardBase} and {@code DataObject}, only because JPA
 * reads {@code @NamedQuery} on an entity or a mapped superclass. Hibernate's annotation processor checks the queries
 * at compile time (a mistake fails the build: -Werror).
 */
@MappedSuperclass
@NamedQuery(name = WizardQueries.MEMBERS_OF,
        query = "select new com.aixpertsoft.hogwarts.dao.views.dto.MemberRelationViewRow(w.house.id, w.id,"
                + " w.type, w.name, w.schoolStatus) from Wizard w where w.house.id in :houseIds order by"
                + " w.house.id, w.name")
@NamedQuery(name = WizardQueries.COUNT_MEMBERS,
        query = "select count(w) from Wizard w where w.house.id = :houseId")
@NamedQuery(name = WizardQueries.PROFESSORS_BY_SUBJECT,
        query = "select p from Professor p where p.subject = :subject order by p.name")
@NamedQuery(name = WizardQueries.WIZARD_OVERVIEW,
        query = "select new com.aixpertsoft.hogwarts.dao.views.dto.WizardOverviewViewRow(w.id, w.type, w.name,"
                + " w.yearOfBirth, w.enrolledOn, w.patronus, w.schoolStatus, h.name) from Wizard w left join"
                + " w.house h where lower(w.name) like lower(:name) order by w.name, w.id")
@NamedQuery(name = WizardQueries.WIZARD_OVERVIEW_COUNT,
        query = "select count(w) from Wizard w where lower(w.name) like lower(:name)")
public abstract class WizardQueries extends DataObject {

    public static final String MEMBERS_OF = "Wizard.membersOf";
    public static final String COUNT_MEMBERS = "Wizard.countMembers";
    public static final String PROFESSORS_BY_SUBJECT = "Wizard.professorsBySubject";
    public static final String WIZARD_OVERVIEW = "view.wizardOverview";
    public static final String WIZARD_OVERVIEW_COUNT = "view.wizardOverview.count";
}
