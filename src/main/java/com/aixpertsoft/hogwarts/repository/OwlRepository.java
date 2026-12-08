package com.aixpertsoft.hogwarts.repository;

import com.aixpertsoft.hogwarts.entity.Wizard;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.UUID;

/** The owls. Ours (generation gap): the generated methods are in {@link OwlRepositoryBase}. */
@Repository
public interface OwlRepository extends OwlRepositoryBase {

    /** An owl delivered a letter: a counter incremented in the database (no read, no lost update). */
    @Query("update Owl set deliveries = deliveries + 1 where id = :id")
    int delivered(UUID id);

    /** The delete rule setNull of WizardOwls: the owls of a deleted wizard have no owner any more. */
    @Query("update Owl set owner = null where owner = :owner")
    int release(Wizard owner);
}
