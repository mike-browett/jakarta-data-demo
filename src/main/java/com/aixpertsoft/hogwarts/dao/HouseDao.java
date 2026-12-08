package com.aixpertsoft.hogwarts.dao;

import com.aixpertsoft.hogwarts.dao.base.HogwartsRelations;
import com.aixpertsoft.hogwarts.dao.base.HouseDaoBase;
import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.jakartadata.core.Conflict;
import com.aixpertsoft.jakartadata.core.RelationDao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** The houses' DAO. Ours (generation gap): the generated part is {@link HouseDaoBase}. */
@ApplicationScoped
public class HouseDao extends HouseDaoBase {

    @Inject
    RelationDao relations;

    /** The delete rule restrict of HouseMembers: a house with members is not deleted. */
    @Override
    protected void beforeDelete(House house) {
        long members = relations.count(HogwartsRelations.HOUSE_MEMBERS, house.getId());
        if (members > 0) throw new Conflict("houseHasMembers", "The house has " + members + " member(s)");
    }
}
