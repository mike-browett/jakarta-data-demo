package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.repository.views.dto.CasterRow;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** A spell as JSON; casters only with ?include=casters. */
public record SpellDto(UUID id, String name, String incantation, SpellCategory category, boolean unforgivable,
                       Integer difficulty, int taughtInYear, Instant creationDate,
                       Instant modificationDate, long changeCount, List<CasterRow> casters) {

    public static SpellDto of(Spell s, List<CasterRow> casters) {
        return new SpellDto(s.getId(), s.getName(), s.getIncantation(), s.getCategory(), s.isUnforgivable(),
                s.getDifficulty(), s.getTaughtInYear(), s.getCreationDate(), s.getModificationDate(),
                s.getChangeCount(), casters);
    }
}
