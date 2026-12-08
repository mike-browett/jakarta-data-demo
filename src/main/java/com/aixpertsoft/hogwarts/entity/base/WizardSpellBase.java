package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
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
/*
 * The queries (JPQL, named): checked at compile time by Hibernate's annotation processor, which also writes their
 * names as constants (WizardSpellBase_.QUERY_...). The DAOs run them.
 */
@NamedQueries({
        @NamedQuery(name = "WizardSpell.link",
                query = "select ws from WizardSpell ws where ws.wizard.id = :wizardId and ws.spell.id = :spellId"),
        @NamedQuery(name = "WizardSpell.linksOf",
                query = "select ws from WizardSpell ws where ws.wizard.id = :wizardId"),
        @NamedQuery(name = "WizardSpell.knownBy",
                query = "select new com.aixpertsoft.hogwarts.dao.views.dto.KnownSpellRelationViewRow(ws.wizard.id, s.id,"
                        + " s.name, s.category, ws.level, ws.favourite, ws.acquiredOn) from WizardSpell ws join ws.spell s"
                        + " where ws.wizard.id in :wizardIds order by ws.wizard.id, ws.favourite desc, ws.level desc,"
                        + " s.name"),
        @NamedQuery(name = "WizardSpell.castersOf",
                query = "select new com.aixpertsoft.hogwarts.dao.views.dto.CasterRelationViewRow(ws.spell.id, w.id,"
                        + " w.name, ws.level, ws.favourite, ws.acquiredOn) from WizardSpell ws join ws.wizard w where"
                        + " ws.spell.id in :spellIds order by ws.spell.id, ws.level desc, w.name"),
        @NamedQuery(name = "WizardSpell.countCasters",
                query = "select count(ws) from WizardSpell ws where ws.spell.id = :spellId"),
        @NamedQuery(name = "WizardSpell.countFavourites",
                query = "select count(ws) from WizardSpell ws where ws.wizard.id = :wizardId and ws.favourite = true")
})
@SequenceGenerator(sequenceName = "wizard_spell_seq", allocationSize = 50)
public abstract class WizardSpellBase extends DataObject {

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
