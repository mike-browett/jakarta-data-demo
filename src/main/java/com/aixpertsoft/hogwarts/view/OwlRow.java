package com.aixpertsoft.hogwarts.view;

import java.util.UUID;

/** An owl, with its owner's id: the relation WizardOwls read for many wizards at once. */
public record OwlRow(UUID ownerId, UUID id, String name, String breed, Integer deliveries) {
}
