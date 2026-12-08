package com.aixpertsoft.hogwarts.repository.entity.base;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;

import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Find;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** GENERATED (generation gap): the spells' repository methods; {@link com.aixpertsoft.hogwarts.repository.entity.SpellRepository SpellRepository} is ours. */
public interface SpellRepositoryBase extends CrudRepository<Spell, Long> {

    @Find
    Optional<Spell> byId(UUID id);

    /** The alternate key byIncantation. */
    @Find
    Optional<Spell> byIncantation(String incantation);

    @Find
    Page<Spell> paged(PageRequest pageRequest, Order<Spell> order);

    /** Several criteria: @Find ANDs its parameters. */
    @Find
    List<Spell> byCategory(SpellCategory category, Order<Spell> order);

    @Delete
    long removeById(@By("id") UUID id);
}
