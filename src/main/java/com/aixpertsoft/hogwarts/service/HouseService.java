package com.aixpertsoft.hogwarts.service;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.repository.entity.HouseRepository;
import com.aixpertsoft.hogwarts.repository.entity.WizardRepository;
import com.aixpertsoft.jakartadata.core.Conflict;
import com.aixpertsoft.jakartadata.core.NotFound;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.UUID;

/**
 * The behaviour around the houses' repository: what our DAO does today (rules, delete rules) has to live in a service,
 * Jakarta Data repositories have no hooks. Request scoped, as the repositories' sessions.
 */
@RequestScoped
@Transactional
public class HouseService {

    @Inject
    HouseRepository houses;

    @Inject
    WizardRepository wizards;

    public House find(UUID id) {
        return houses.byId(id).orElseThrow(() -> new NotFound("House", id));
    }

    public House create(House house) {
        return houses.insert(house);
    }

    /** Optimistic locking: the client sends the changeCount it read; a stale one fails the update (409). */
    public House update(UUID id, long changeCount, java.util.function.Consumer<House> change) {
        House house = find(id);
        house.setChangeCount(changeCount);
        change.accept(house);
        return houses.update(house);
    }

    /** The delete rule restrict of HouseMembers: a house with members is not deleted. */
    public void delete(UUID id) {
        long members = wizards.countMembers(id);
        if (members > 0) throw new Conflict("houseHasMembers", "The house has " + members + " member(s)");
        if (houses.removeById(id) == 0) throw new NotFound("House", id);
    }
}
