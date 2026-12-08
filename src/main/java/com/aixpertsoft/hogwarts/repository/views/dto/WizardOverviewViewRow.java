package com.aixpertsoft.hogwarts.repository.views.dto;

import com.aixpertsoft.hogwarts.entity.SchoolStatus;

import java.time.LocalDate;
import java.util.UUID;

/** The view WizardOverview: one flat row per wizard (or professor), with the name of the house. */
public record WizardOverviewViewRow(UUID id, String type, String name, Integer yearOfBirth, LocalDate enrolledOn,
                             String patronus, SchoolStatus schoolStatus, String house) {
}
