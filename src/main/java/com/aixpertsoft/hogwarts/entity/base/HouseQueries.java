package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQuery;

/**
 * GENERATED: the queries of a house and of the views it is the first entity of, JPQL, named. Run
 * by HouseDaoBase through the name constants below.
 *
 * <p>A {@code @MappedSuperclass} with no attribute, between {@code HouseBase} and {@code DataObject}, only because JPA
 * reads {@code @NamedQuery} on an entity or a mapped superclass. Hibernate's annotation processor checks the queries
 * at compile time (a mistake fails the build: -Werror).
 */
@MappedSuperclass
@NamedQuery(name = HouseQueries.BY_NAME,
        query = "select h from House h where h.name = :name")
@NamedQuery(name = HouseQueries.HOUSE_ROSTER,
        query = "select new com.aixpertsoft.hogwarts.dao.views.dto.HouseRosterViewRow(h.id, h.name, h.founder,"
                + " h.animal, count(w)) from House h left join Wizard w on w.house = h group by h.id, h.name,"
                + " h.founder, h.animal order by h.name")
public abstract class HouseQueries extends DataObject {

    public static final String BY_NAME = "House.byName";
    public static final String HOUSE_ROSTER = "view.houseRoster";
}
