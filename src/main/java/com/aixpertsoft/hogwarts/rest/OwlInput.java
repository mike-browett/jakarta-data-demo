package com.aixpertsoft.hogwarts.rest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** An owl to create or change; owner: the owner's id. adoptedOn and lastSeen default to today and now. */
public record OwlInput(@NotBlank @Size(max = 60) String name, @NotBlank String breed, @Size(max = 60) String plumage,
                       @Min(0) Integer deliveries, @Pattern(regexp = "ACME-[A-Z]{1,15}") String ringNumber,
                       LocalDate adoptedOn, Instant lastSeen, UUID owner, Long changeCount) {
}
