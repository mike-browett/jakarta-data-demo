package com.aixpertsoft.hogwarts.service;

import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.repository.entity.SpellRepository;
import com.aixpertsoft.hogwarts.repository.entity.WizardRepository;
import com.aixpertsoft.hogwarts.repository.entity.WizardSpellRepository;
import com.aixpertsoft.jakartadata.core.NotFound;
import com.aixpertsoft.jakartadata.core.RuleViolation;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The wizards' behaviour, as the model describes it: a "before" handler (tidyNames), validations (houseWhenEnrolled,
 * enrolledNotInFuture, schoolStatusFlow, graduatesKeepTheirHouse) and the delete rules of the relations. Our DAO runs
 * these from the model; with Jakarta Data a service calls them around the repository.
 */
@RequestScoped
@Transactional
public class WizardService {

    /** schoolStatusFlow: the allowed changes of SchoolStatus. */
    private static final Map<SchoolStatus, Set<SchoolStatus>> TRANSITIONS = Map.of(
            SchoolStatus.ENROLLED, Set.of(SchoolStatus.GRADUATED, SchoolStatus.EXPELLED),
            SchoolStatus.EXPELLED, Set.of(SchoolStatus.ENROLLED),
            SchoolStatus.GRADUATED, Set.of());

    @Inject
    WizardRepository wizards;

    @Inject
    WizardSpellRepository wizardSpells;

    @Inject
    SpellRepository spells;

    public Wizard find(UUID id) {
        return wizards.withHouse(id).orElseThrow(() -> new NotFound("Wizard", id));
    }

    public Wizard create(Wizard wizard) {
        if (wizard.getSchoolStatus() != SchoolStatus.ENROLLED) {
            throw new RuleViolation("schoolStatusFlow", "A new wizard is ENROLLED, not " + wizard.getSchoolStatus());
        }
        tidyNames(wizard);
        check(wizard);
        return wizards.insert(wizard);
    }

    /** Reads the wizard, applies the change, checks the rules against the old values, writes with optimistic locking. */
    public Wizard update(UUID id, long changeCount, java.util.function.Consumer<Wizard> change) {
        Wizard wizard = find(id);
        SchoolStatus oldStatus = wizard.getSchoolStatus();
        UUID oldHouse = wizard.getHouse() == null ? null : wizard.getHouse().getId();
        wizard.setChangeCount(changeCount);
        change.accept(wizard);
        if (wizard.getSchoolStatus() != oldStatus && !TRANSITIONS.get(oldStatus).contains(wizard.getSchoolStatus())) {
            throw new RuleViolation("schoolStatusFlow", "SchoolStatus cannot change from " + oldStatus + " to " + wizard.getSchoolStatus());
        }
        UUID newHouse = wizard.getHouse() == null ? null : wizard.getHouse().getId();
        if (oldStatus == SchoolStatus.GRADUATED && !java.util.Objects.equals(oldHouse, newHouse)) {
            throw new RuleViolation("graduatesKeepTheirHouse", "A graduate keeps their house");
        }
        tidyNames(wizard);
        check(wizard);
        return wizards.update(wizard);
    }

    /**
     * The delete rule of WizardSpell, run here as our DAO does with "events": the wizard's spell links go
     * (cascadeLinks).
     */
    public void delete(UUID id) {
        Wizard wizard = find(id);
        wizardSpells.unlinkAll(wizard);
        wizards.delete(wizard);
    }

    public WizardSpell learn(UUID wizardId, UUID spellId, int level, boolean favourite, LocalDate acquiredOn) {
        if (acquiredOn != null && acquiredOn.isAfter(LocalDate.now())) {
            throw new RuleViolation("acquiredNotInFuture", "AcquiredOn is in the future");
        }
        Wizard wizard = find(wizardId);
        var spell = spells.byId(spellId).orElseThrow(() -> new NotFound("Spell", spellId));
        WizardSpell link = wizardSpells.link(wizardId, spellId).orElseGet(WizardSpell::new);
        link.setWizard(wizard);
        link.setSpell(spell);
        link.setLevel(level);
        link.setFavourite(favourite);
        if (acquiredOn != null) link.setAcquiredOn(acquiredOn);
        return wizardSpells.save(link);
    }

    public void forget(UUID wizardId, UUID spellId) {
        Wizard wizard = find(wizardId);
        var spell = spells.byId(spellId).orElseThrow(() -> new NotFound("Spell", spellId));
        if (wizardSpells.unlink(wizard, spell) == 0) throw new NotFound("WizardSpell", spellId);
    }

    /** The "before" handler tidyNames: no leading, trailing or repeated spaces. */
    private static void tidyNames(Wizard wizard) {
        if (wizard.getName() != null) wizard.setName(wizard.getName().trim().replaceAll("\\s+", " "));
    }

    private static void check(Wizard wizard) {
        if (wizard.getEnrolledOn() != null && wizard.getHouse() == null) {
            throw new RuleViolation("houseWhenEnrolled", "A wizard enrolled at Hogwarts belongs to a house");
        }
        if (wizard.getEnrolledOn() != null && wizard.getEnrolledOn().isAfter(LocalDate.now())) {
            throw new RuleViolation("enrolledNotInFuture", "EnrolledOn is in the future");
        }
        if (wizard instanceof Professor p && (p.getSubject() == null || p.getSubject().isBlank())) {
            throw new RuleViolation("subjectRequired", "A professor teaches a subject");
        }
    }
}
