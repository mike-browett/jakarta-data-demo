package com.aixpertsoft.hogwarts.rest.dto;

import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wand;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * The requests that write a wizard: {@link Create} (POST) and {@link Update} (PUT, with the changeCount read).
 * type PROFESSOR (with a subject) makes a professor; house: the house's id.
 */
public final class WizardRequests {

    private WizardRequests() {
    }

    /**
     * The attributes of a wizard a client may set. The mapping to the entity is in the resource: the house is read
     * through a repository.
     */
    public interface Fields {
        String type();
        String name();
        Integer yearOfBirth();
        LocalDate enrolledOn();
        String patronus();
        Wand wand();
        Map<String, Object> trunk();
        SchoolStatus schoolStatus();
        UUID house();
        String subject();

        default boolean professor() {
            return "PROFESSOR".equals(type());
        }
    }

    public record Create(String type, @NotBlank @Size(max = 120) String name, @Min(1000) @Max(2100) Integer yearOfBirth,
                         LocalDate enrolledOn, String patronus, Wand wand, Map<String, Object> trunk,
                         SchoolStatus schoolStatus, UUID house, String subject) implements Fields {
    }

    /** changeCount: the one read; a stale one is refused (409, optimistic locking). */
    public record Update(String type, @NotBlank @Size(max = 120) String name, @Min(1000) @Max(2100) Integer yearOfBirth,
                         LocalDate enrolledOn, String patronus, Wand wand, Map<String, Object> trunk,
                         SchoolStatus schoolStatus, UUID house, String subject,
                         @NotNull Long changeCount) implements Fields {
    }
}
