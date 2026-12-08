package com.aixpertsoft.hogwarts.repository.views.dto;

import java.time.LocalDate;
import java.util.UUID;

/** A wizard who knows a spell, with the spell's id: the relation WizardSpell read for many spells at once. */
public record CasterRelationViewRow(UUID spellId, UUID wizardId, String wizard, int level, boolean favourite, LocalDate acquiredOn) {
}
