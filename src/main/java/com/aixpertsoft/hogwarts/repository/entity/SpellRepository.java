package com.aixpertsoft.hogwarts.repository.entity;

import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.repository.entity.base.SpellRepositoryBase;

import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

/** The spells. Ours (generation gap): the generated methods are in {@link SpellRepositoryBase}. */
@Repository
public interface SpellRepository extends SpellRepositoryBase {

    /** A bulk update in JDQL: one statement, no entity read. Returns how many rows changed. */
    @Query("update Spell set difficulty = difficulty + 1 where category = :category and difficulty < 5")
    int makeHarder(SpellCategory category);
}
