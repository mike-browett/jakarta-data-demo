package com.aixpertsoft.hogwarts.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/** The requests that write the relation WizardSpell. */
public final class WizardSpellRequests {

    private WizardSpellRequests() {
    }

    /**
     * A wizard learns a spell, or changes what it knows of it (POST /wizards/{id}/spells): the link and its fields;
     * acquiredOn: today when not given.
     */
    public record Learn(@NotNull UUID spell, @Min(1) @Max(9) int level, boolean favourite, LocalDate acquiredOn) {
    }
}
