package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.Owl;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** An owl as JSON. */
public record OwlDto(UUID id, String name, String breed, String plumage, Integer deliveries, String ringNumber,
                     LocalDate adoptedOn, Instant lastSeen, UUID owner, String ownerName, long changeCount) {

    static OwlDto of(Owl o) {
        return new OwlDto(o.getId(), o.getName(), o.getBreed(), o.getPlumage(), o.getDeliveries(), o.getRingNumber(),
                o.getAdoptedOn(), o.getLastSeen(), o.getOwner() == null ? null : o.getOwner().getId(),
                o.getOwner() == null ? null : o.getOwner().getName(), o.getChangeCount());
    }
}
