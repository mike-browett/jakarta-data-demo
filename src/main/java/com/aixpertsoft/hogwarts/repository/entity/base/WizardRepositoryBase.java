package com.aixpertsoft.hogwarts.repository.entity.base;

import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.repository.views.dto.MemberRelationViewRow;

import jakarta.data.Order;
import jakarta.data.page.CursoredPage;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** GENERATED (generation gap): the wizards' repository methods; {@link com.aixpertsoft.hogwarts.repository.entity.WizardRepository WizardRepository} is ours. Professors included. */
public interface WizardRepositoryBase extends CrudRepository<Wizard, Long> {

    @Find
    Optional<Wizard> byId(UUID id);

    /**
     * With its house. The repositories run on a StatelessSession: nothing is loaded lazily afterwards, what is read
     * is fetched by the query.
     */
    @Query("from Wizard w left join fetch w.house where w.id = :id")
    Optional<Wizard> withHouse(UUID id);

    /** A page (offset pagination: page numbers, a total), with the houses. */
    @Query("from Wizard w left join fetch w.house")
    Page<Wizard> paged(PageRequest pageRequest, Order<Wizard> order);

    /** A page after (or before) a cursor: the sort key of the last row seen. Stable when rows are inserted meanwhile. */
    @Query("from Wizard w left join fetch w.house")
    CursoredPage<Wizard> cursored(PageRequest pageRequest, Order<Wizard> order);

    /** The relation HouseMembers for many houses in one query (no query per house). */
    @Query("select w.house.id, w.id, w.type, w.name, w.schoolStatus from Wizard w where w.house.id in :houseIds order by w.house.id, w.name")
    List<MemberRelationViewRow> membersOf(Collection<UUID> houseIds);

    @Query("select count(w) from Wizard w where w.house.id = :houseId")
    long countMembers(UUID houseId);

    @Delete
    long removeById(@By("id") UUID id);
}
