package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.SpellCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** A spell to create or change; inventedBy: the inventor's id. */
public record SpellInput(@NotBlank @Size(max = 80) String name, @Size(max = 80) String incantation,
                         @NotNull SpellCategory category, boolean unforgivable, @Min(1) @Max(5) Integer difficulty,
                         @Min(1) @Max(7) Integer taughtInYear, UUID inventedBy, Long changeCount) {
}
