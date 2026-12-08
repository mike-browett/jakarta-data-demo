package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.view.CasterRow;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** A spell as JSON; casters only with ?include=casters. */
public record SpellDto(UUID id, String name, String incantation, SpellCategory category, boolean unforgivable,
                       Integer difficulty, int taughtInYear, UUID inventedBy, Instant creationDate,
                       Instant modificationDate, long changeCount, List<CasterRow> casters) {

    /** inventedBy: the inventor's id, or null when the query did not fetch the inventor. */
    static SpellDto of(Spell s, UUID inventedBy, List<CasterRow> casters) {
        return new SpellDto(s.getId(), s.getName(), s.getIncantation(), s.getCategory(), s.isUnforgivable(),
                s.getDifficulty(), s.getTaughtInYear(), inventedBy, s.getCreationDate(), s.getModificationDate(),
                s.getChangeCount(), casters);
    }
}
