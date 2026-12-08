package com.aixpertsoft.hogwarts.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/** A wizard learns a spell (the relation WizardSpell and its attributes); acquiredOn: today when not given. */
public record LearnInput(@NotNull UUID spell, @Min(1) @Max(9) int level, boolean favourite,
                         LocalDate acquiredOn) {
}
