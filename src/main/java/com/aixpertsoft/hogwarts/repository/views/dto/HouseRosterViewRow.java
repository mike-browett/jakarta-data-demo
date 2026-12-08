package com.aixpertsoft.hogwarts.repository.views.dto;

import java.util.UUID;

/** The view HouseRoster: one flat row per house, with how many members it has (an aggregate). */
public record HouseRosterViewRow(UUID id, String name, String founder, String animal, long members) {
}
