package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.WizardSpell;

import java.time.LocalDate;

/** A spell a wizard knows (Wizard.spells): the link's own attributes, and the spell itself, as /spells has it. */
public record WizardSpellDTO(int level, boolean favourite, LocalDate acquiredOn, SpellDTO spell) {

    public static WizardSpellDTO of(WizardSpell link) {
        return new WizardSpellDTO(link.getLevel(), link.isFavourite(), link.getAcquiredOn(), SpellDTO.of(link.getSpell(), null));
    }
}
