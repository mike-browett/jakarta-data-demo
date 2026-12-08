package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.Wizard;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.SequenceGenerator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * GENERATED (generation gap): the many-to-many relation WizardSpell as an entity, because it has attributes of its
 * own (level, favourite); {@link com.aixpertsoft.hogwarts.entity.WizardSpell WizardSpell} is the entity.
 */
@MappedSuperclass
public abstract class WizardSpellBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "wizard_spell_seq")
    @SequenceGenerator(name = "wizard_spell_seq", sequenceName = "wizard_spell_seq", allocationSize = 50)
    @Column(name = "objnr")
    private Long objNr;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wizard_objnr", nullable = false)
    private Wizard wizard;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "spell_objnr", nullable = false)
    private Spell spell;

    @Min(1)
    @Max(9)
    @Column(nullable = false)
    private int level;

    @Column(nullable = false)
    private boolean favourite;

    /** When the wizard learnt the spell; today when not given. */
    @Column(name = "acquired_on", nullable = false)
    private LocalDate acquiredOn = LocalDate.now();

    public Long getObjNr() { return objNr; }
    public Wizard getWizard() { return wizard; }
    public void setWizard(Wizard wizard) { this.wizard = wizard; }
    public Spell getSpell() { return spell; }
    public void setSpell(Spell spell) { this.spell = spell; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public boolean isFavourite() { return favourite; }
    public void setFavourite(boolean favourite) { this.favourite = favourite; }
    public LocalDate getAcquiredOn() { return acquiredOn; }
    public void setAcquiredOn(LocalDate acquiredOn) { this.acquiredOn = acquiredOn; }
}
