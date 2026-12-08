package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.jakartadata.core.events.Changes;
import com.aixpertsoft.jakartadata.core.events.Committed;
import com.aixpertsoft.jakartadata.core.events.EntityListeners;
import com.aixpertsoft.jakartadata.core.events.ListenerRegistree;
import com.aixpertsoft.jakartadata.core.events.Validation;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The rules of the wizards, registered in code (a {@link ListenerRegistree}): a validator before the write (all its
 * violations together, a 422), and a log after the commit, asynchronous. {@link WizardSpellRules} and
 * {@link WelcomeMail} show the other way, the annotations.
 */
@ApplicationScoped
public class WizardRules implements ListenerRegistree {

    private static final System.Logger LOG = System.getLogger(WizardRules.class.getName());

    /** schoolStatusFlow: the allowed changes of SchoolStatus. */
    private static final Map<SchoolStatus, Set<SchoolStatus>> TRANSITIONS = Map.of(
            SchoolStatus.ENROLLED, Set.of(SchoolStatus.GRADUATED, SchoolStatus.EXPELLED),
            SchoolStatus.EXPELLED, Set.of(SchoolStatus.ENROLLED),
            SchoolStatus.GRADUATED, Set.of());

    @Override
    public void register(EntityListeners listeners) {
        listeners.on(Wizard.class).validate("wizardRules", WizardRules::validate);
        listeners.on(Wizard.class).afterCommitAsync().modified("logRename", WizardRules::logRename);
    }

    private static void validate(Validation<Wizard> v) {
        Wizard wizard = v.entity();
        if (v.created() && wizard.getSchoolStatus() != SchoolStatus.ENROLLED) {
            v.reject("schoolStatusFlow", "A new wizard is ENROLLED, not " + wizard.getSchoolStatus());
        }
        if (!v.created()) checkTransition(v, wizard, v.changes());
        if (wizard.getEnrolledOn() != null && wizard.getEnrolledOn().isAfter(LocalDate.now())) {
            v.reject("enrolledNotInFuture", "EnrolledOn is in the future");
        }
        if (wizard.getEnrolledOn() != null && wizard.getHouse() == null) {
            v.reject("houseWhenEnrolled", "A wizard enrolled at Hogwarts belongs to a house");
        }
        if (wizard instanceof Professor p && (p.getSubject() == null || p.getSubject().isBlank())) {
            v.reject("subjectRequired", "A professor teaches a subject");
        }
    }

    /** schoolStatusFlow and graduatesKeepTheirHouse: against the values before the modification. */
    private static void checkTransition(Validation<Wizard> v, Wizard wizard, Changes changes) {
        if (changes.changed("schoolStatus")) {
            SchoolStatus from = (SchoolStatus) changes.before("schoolStatus");
            SchoolStatus to = (SchoolStatus) changes.after("schoolStatus");
            if (!TRANSITIONS.get(from).contains(to)) {
                v.reject("schoolStatusFlow", "SchoolStatus cannot change from " + from + " to " + to);
            }
        }
        Object statusBefore = changes.changed("schoolStatus") ? changes.before("schoolStatus") : wizard.getSchoolStatus();
        if (changes.changed("house") && statusBefore == SchoolStatus.GRADUATED) {
            v.reject("graduatesKeepTheirHouse", "A graduate keeps their house");
        }
    }

    /** After the commit, in another thread: the wizards renamed by the transaction. */
    private static void logRename(List<Committed<Wizard>> modified) {
        for (Committed<Wizard> c : modified) {
            if (c.changes().changed("name")) {
                LOG.log(System.Logger.Level.INFO, "Wizard {0} renamed: {1} -> {2} (thread {3})", c.id(),
                        c.changes().before("name"), c.changes().after("name"), Thread.currentThread().getName());
            }
        }
    }
}
