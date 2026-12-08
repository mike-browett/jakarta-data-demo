package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.repository.views.dto.MemberRelationViewRow;

import java.util.List;
import java.util.UUID;

/** A house as JSON; members only with ?include=members (read for the whole page in one query). */
public record HouseDTO(UUID id, String name, String founder, String animal, String colors, String ghost,
                       long changeCount, List<MemberRelationViewRow> members) {

    public static HouseDTO of(House h, List<MemberRelationViewRow> members) {
        return new HouseDTO(h.getId(), h.getName(), h.getFounder(), h.getAnimal(), h.getColors(), h.getGhost(),
                h.getChangeCount(), members);
    }
}
