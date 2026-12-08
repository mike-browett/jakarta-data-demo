package com.aixpertsoft.hogwarts.repository.views.dto;

import com.aixpertsoft.hogwarts.entity.SpellCategory;

import java.util.UUID;

/** The view SpellBook: one flat row per spell. */
public record SpellBookViewRow(UUID id, String name, String incantation, SpellCategory category, boolean unforgivable,
                             Integer difficulty) {
}
