package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** The requests that write a spell: {@link Create} (POST) and {@link Update} (PUT, with the changeCount read). */
public final class SpellRequests {

    private SpellRequests() {
    }

    /** The attributes of a spell a client may set; difficulty and taughtInYear default to 1. */
    public interface Fields {
        String name();
        String incantation();
        SpellCategory category();
        boolean unforgivable();
        Integer difficulty();
        Integer taughtInYear();

        default void applyTo(Spell s) {
            s.setName(name());
            s.setIncantation(incantation());
            s.setCategory(category());
            s.setUnforgivable(unforgivable());
            s.setDifficulty(difficulty() == null ? 1 : difficulty());
            s.setTaughtInYear(taughtInYear() == null ? 1 : taughtInYear());
        }
    }

    public record Create(@NotBlank @Size(max = 80) String name, @Size(max = 80) String incantation,
                         @NotNull SpellCategory category, boolean unforgivable, @Min(1) @Max(5) Integer difficulty,
                         @Min(1) @Max(7) Integer taughtInYear) implements Fields {
    }

    /** changeCount: the one read; a stale one is refused (409, optimistic locking). */
    public record Update(@NotBlank @Size(max = 80) String name, @Size(max = 80) String incantation,
                         @NotNull SpellCategory category, boolean unforgivable, @Min(1) @Max(5) Integer difficulty,
                         @Min(1) @Max(7) Integer taughtInYear, @NotNull Long changeCount) implements Fields {
    }
}
