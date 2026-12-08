package com.aixpertsoft.hogwarts.repository.views.dto;

import com.aixpertsoft.hogwarts.entity.SchoolStatus;

import java.util.UUID;

/** A member of a house, with the house's id: the relation HouseMembers read for many houses at once. */
public record MemberRelationViewRow(UUID houseId, UUID id, String type, String name, SchoolStatus schoolStatus) {
}
