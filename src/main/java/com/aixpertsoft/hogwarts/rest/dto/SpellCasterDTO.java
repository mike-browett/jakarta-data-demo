package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.WizardSpell;

import java.time.LocalDate;

/** A wizard who knows a spell (Spell.casters): the link's own attributes, and the wizard itself, as /wizards has it. */
public record SpellCasterDTO(int level, boolean favourite, LocalDate acquiredOn, WizardDTO wizard) {

    public static SpellCasterDTO of(WizardSpell link) {
        return new SpellCasterDTO(link.getLevel(), link.isFavourite(), link.getAcquiredOn(), WizardDTO.of(link.getWizard(), null));
    }
}
