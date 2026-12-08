package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wand;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/** A wizard to create or change. type PROFESSOR (with a subject) makes a professor; house: the house's id. */
public record WizardInput(String type, @NotBlank @Size(max = 120) String name, @Min(1000) @Max(2100) Integer yearOfBirth,
                          LocalDate enrolledOn, String patronus, Wand wand, Map<String, Object> trunk,
                          SchoolStatus schoolStatus, UUID house, String subject, Long changeCount) {

    public boolean professor() {
        return "PROFESSOR".equals(type);
    }
}
