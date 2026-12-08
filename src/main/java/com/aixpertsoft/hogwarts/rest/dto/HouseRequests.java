package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.House;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The requests that write a house: {@link Create} (POST) and {@link Update} (PUT, with the changeCount read). Both
 * carry the house's attributes ({@link Fields}), so that the JSON stays flat and the mapping is written once.
 */
public final class HouseRequests {

    private HouseRequests() {
    }

    /** The attributes of a house a client may set. */
    public interface Fields {
        String name();
        String founder();
        String animal();
        String colors();
        String ghost();

        default void applyTo(House h) {
            h.setName(name());
            h.setFounder(founder());
            h.setAnimal(animal());
            h.setColors(colors());
            h.setGhost(ghost());
        }
    }

    public record Create(@NotBlank @Size(max = 40) String name, @Size(max = 120) String founder, String animal,
                         @Size(max = 60) String colors, @Size(max = 80) String ghost) implements Fields {
    }

    /** changeCount: the one read; a stale one is refused (409, optimistic locking). */
    public record Update(@NotBlank @Size(max = 40) String name, @Size(max = 120) String founder, String animal,
                         @Size(max = 60) String colors, @Size(max = 80) String ghost,
                         @NotNull Long changeCount) implements Fields {
    }
}
