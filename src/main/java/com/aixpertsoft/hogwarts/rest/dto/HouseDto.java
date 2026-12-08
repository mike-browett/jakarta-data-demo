package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.repository.views.dto.MemberRow;

import java.util.List;
import java.util.UUID;

/** A house as JSON; members only with ?include=members (read for the whole page in one query). */
public record HouseDto(UUID id, String name, String founder, String animal, String colors, String ghost,
                       long changeCount, List<MemberRow> members) {

    public static HouseDto of(House h, List<MemberRow> members) {
        return new HouseDto(h.getId(), h.getName(), h.getFounder(), h.getAnimal(), h.getColors(), h.getGhost(),
                h.getChangeCount(), members);
    }
}
