package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.base.HouseBase_;
import com.aixpertsoft.jakartadata.core.Dao;

import java.util.Optional;

/**
 * GENERATED (generation gap): the houses' DAO, its queries (named on HouseBase). {@link com.aixpertsoft.hogwarts.dao.HouseDao
 * HouseDao} is ours.
 */
public abstract class HouseDaoBase extends Dao<House> {

    protected HouseDaoBase() {
        super(House.class);
    }

    /** A unique attribute. */
    public Optional<House> byName(String name) {
        return em.createNamedQuery(HouseBase_.QUERY_HOUSE_BY_NAME, House.class)
                .setParameter("name", name)
                .getResultStream().findFirst();
    }
}
