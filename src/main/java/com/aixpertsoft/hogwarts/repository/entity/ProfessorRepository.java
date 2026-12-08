package com.aixpertsoft.hogwarts.repository.entity;

import com.aixpertsoft.hogwarts.entity.Professor;

import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;
import jakarta.data.repository.OrderBy;
import jakarta.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** The professors: a repository of a subclass (only rows with type PROFESSOR). One interface, no generation gap. */
@Repository
public interface ProfessorRepository extends CrudRepository<Professor, Long> {

    @Find
    Optional<Professor> byId(UUID id);

    /**
     * A static order (@OrderBy) instead of one given at run time. A @Find would leave house a proxy that cannot be
     * loaded later (a stateless session has no lazy loading): join fetch it.
     */
    @Query("from Professor p left join fetch p.house where p.subject = :subject")
    @OrderBy("name")
    List<Professor> bySubject(String subject);
}
