package com.aixpertsoft.hogwarts.repository;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** GENERATED (generation gap): the spells' repository methods; {@link SpellRepository} is ours. */
public interface SpellRepositoryBase extends CrudRepository<Spell, Long> {

    @Find
    Optional<Spell> byId(UUID id);

    /** The alternate key byIncantation. */
    @Find
    Optional<Spell> byIncantation(String incantation);

    /** A page, with the inventors (fetched). */
    @Query("from Spell s left join fetch s.inventedBy")
    Page<Spell> paged(PageRequest pageRequest, Order<Spell> order);

    /** Several criteria: @Find ANDs its parameters. */
    @Find
    List<Spell> byCategory(SpellCategory category, Order<Spell> order);

    /** With the inventor (fetched: no lazy loading on a StatelessSession). */
    @Query("from Spell s left join fetch s.inventedBy where s.id = :id")
    Optional<Spell> withInventor(UUID id);

    @Delete
    long removeById(@By("id") UUID id);
}
