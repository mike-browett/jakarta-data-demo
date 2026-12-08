package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wand;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.repository.views.dto.KnownSpellRelationViewRow;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A wizard (or professor) as JSON. The house comes from the query (fetched); spells only with
 * ?include=spells, read for the whole page in one query.
 */
public record WizardDTO(UUID id, String type, String name, Integer yearOfBirth, LocalDate enrolledOn, String patronus,
                        Wand wand, Map<String, Object> trunk, SchoolStatus schoolStatus, UUID house, String houseName,
                        String subject, Instant creationDate, Instant modificationDate, long changeCount,
                        List<KnownSpellRelationViewRow> spells) {

    public static WizardDTO of(Wizard w, List<KnownSpellRelationViewRow> spells) {
        return new WizardDTO(w.getId(), w instanceof Professor ? "PROFESSOR" : "WIZARD", w.getName(), w.getYearOfBirth(),
                w.getEnrolledOn(), w.getPatronus(), w.getWand(), w.getTrunk(), w.getSchoolStatus(),
                w.getHouse() == null ? null : w.getHouse().getId(), w.getHouse() == null ? null : w.getHouse().getName(),
                w instanceof Professor p ? p.getSubject() : null, w.getCreationDate(), w.getModificationDate(),
                w.getChangeCount(), spells);
    }
}
