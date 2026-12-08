package com.aixpertsoft.hogwarts.repository.views;

import com.aixpertsoft.hogwarts.repository.views.dto.HouseRosterViewRow;
import com.aixpertsoft.hogwarts.repository.views.dto.SpellBookViewRow;
import com.aixpertsoft.hogwarts.repository.views.dto.WizardOverviewViewRow;

import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.List;

/**
 * The views: flat rows (records) selected with JDQL/HQL, a repository with no entity of its own. A page of a view
 * counts its rows with a count query Hibernate derives from the query.
 */
@Repository
public interface HogwartsViews {

    @Query("select w.id, w.type, w.name, w.yearOfBirth, w.enrolledOn, w.patronus, w.schoolStatus, h.name"
            + " from Wizard w left join w.house h where lower(w.name) like lower(:name) order by w.name, w.id")
    Page<WizardOverviewViewRow> wizardOverview(String name, PageRequest pageRequest);

    @Query("select s.id, s.name, s.incantation, s.category, s.unforgivable, s.difficulty"
            + " from Spell s"
            + " where lower(s.name) like lower(:name) or lower(s.incantation) like lower(:name) order by s.name, s.id")
    Page<SpellBookViewRow> spellBook(String name, PageRequest pageRequest);

    @Query("select h.id, h.name, h.founder, h.animal, count(w) from House h left join Wizard w on w.house = h"
            + " group by h.id, h.name, h.founder, h.animal order by h.name")
    List<HouseRosterViewRow> houseRoster();
}
