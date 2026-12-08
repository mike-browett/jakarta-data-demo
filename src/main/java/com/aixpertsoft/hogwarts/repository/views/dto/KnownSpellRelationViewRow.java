package com.aixpertsoft.hogwarts.repository.views.dto;

import com.aixpertsoft.hogwarts.entity.SpellCategory;

import java.time.LocalDate;
import java.util.UUID;

/** A spell a wizard knows, with the wizard's id: the relation WizardSpell read for many wizards at once. */
public record KnownSpellRelationViewRow(UUID wizardId, UUID spellId, String spell, SpellCategory category, int level, boolean favourite,
                            LocalDate acquiredOn) {
}
