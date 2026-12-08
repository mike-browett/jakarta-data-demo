package com.aixpertsoft.hogwarts.entity;

import com.aixpertsoft.hogwarts.entity.base.ProfessorBase;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** A professor: a wizard who teaches a subject. Ours (generation gap); the columns are in {@link ProfessorBase}. */
@Entity
@DiscriminatorValue("PROFESSOR")
public class Professor extends ProfessorBase {
}
