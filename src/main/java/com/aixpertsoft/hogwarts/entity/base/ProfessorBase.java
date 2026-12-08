package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.hogwarts.entity.Wizard;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * GENERATED (generation gap): what a professor adds to a wizard; {@link com.aixpertsoft.hogwarts.entity.Professor Professor} is the entity. A subclass in the
 * generation gap: base of the subclass, extending the parent's own class.
 */
@MappedSuperclass
public abstract class ProfessorBase extends Wizard {

    /** A value of the list Subject; required for a professor (the column is nullable: wizards share the table). */
    @NotBlank
    @Size(max = 40)
    @Column(length = 40)
    private String subject;

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}
