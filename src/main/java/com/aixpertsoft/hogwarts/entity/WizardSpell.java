package com.aixpertsoft.hogwarts.entity;

import com.aixpertsoft.hogwarts.entity.base.WizardSpellBase;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** A wizard knows a spell, at a level. Ours (generation gap); the columns are in {@link WizardSpellBase}. */
@Entity
@Table(name = "wizard_spell", uniqueConstraints = @UniqueConstraint(columnNames = {"wizard_objnr", "spell_objnr"}))
public class WizardSpell extends WizardSpellBase {
}
