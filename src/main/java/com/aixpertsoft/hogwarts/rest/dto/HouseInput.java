package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.House;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A house to create or change (all its attributes; changeCount: the one read, for an update). */
public record HouseInput(@NotBlank @Size(max = 40) String name, @Size(max = 120) String founder, String animal,
                         @Size(max = 60) String colors, @Size(max = 80) String ghost, Long changeCount) {

    public void applyTo(House h) {
        h.setName(name);
        h.setFounder(founder);
        h.setAnimal(animal);
        h.setColors(colors);
        h.setGhost(ghost);
    }
}
