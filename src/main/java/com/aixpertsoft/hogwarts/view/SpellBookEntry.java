package com.aixpertsoft.hogwarts.view;

import com.aixpertsoft.hogwarts.entity.SpellCategory;

import java.util.UUID;

/** The view SpellBook: one flat row per spell, with the name of its inventor. */
public record SpellBookEntry(UUID id, String name, String incantation, SpellCategory category, boolean unforgivable,
                             Integer difficulty, String inventedBy) {
}
