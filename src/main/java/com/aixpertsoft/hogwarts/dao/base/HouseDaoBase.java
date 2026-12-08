package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.dao.views.dto.HouseRosterViewRow;
import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.base.HouseQueries;
import com.aixpertsoft.jakartadata.core.Dao;

import java.util.List;
import java.util.Optional;

/**
 * GENERATED (generation gap): the houses' DAO, its queries (named in HouseQueries). {@link com.aixpertsoft.hogwarts.dao.HouseDao
 * HouseDao} is ours.
 */
public abstract class HouseDaoBase extends Dao<House> {

    protected HouseDaoBase() {
        super(House.class);
    }

    /** A unique attribute. */
    public Optional<House> byName(String name) {
        return em.createNamedQuery(HouseQueries.BY_NAME, House.class)
                .setParameter("name", name)
                .getResultStream().findFirst();
    }

    /** The view houseRoster: the houses with their number of members. */
    public List<HouseRosterViewRow> houseRoster() {
        return em.createNamedQuery(HouseQueries.HOUSE_ROSTER, HouseRosterViewRow.class).getResultList();
    }
}
