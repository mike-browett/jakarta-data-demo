package com.aixpertsoft.hogwarts.repository;

import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity.Wizard;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

/** The spells. Ours (generation gap): the generated methods are in {@link SpellRepositoryBase}. */
@Repository
public interface SpellRepository extends SpellRepositoryBase {

    /** A bulk update in JDQL: one statement, no entity read. Returns how many rows changed. */
    @Query("update Spell set difficulty = difficulty + 1 where category = :category and difficulty < 5")
    int makeHarder(SpellCategory category);

    /** The delete rule setNull of SpellInventor: the spells of a deleted wizard lose their inventor. */
    @Query("update Spell set inventedBy = null where inventedBy = :wizard")
    int forgetInventor(Wizard wizard);
}
