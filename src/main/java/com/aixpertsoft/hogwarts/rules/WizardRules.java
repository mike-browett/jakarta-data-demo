package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.hogwarts.dao.WizardSpellDao;
import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.jakartadata.core.RuleViolation;
import com.aixpertsoft.jakartadata.core.events.Changes;
import com.aixpertsoft.jakartadata.core.events.EntityCommitted;
import com.aixpertsoft.jakartadata.core.events.EntityListenerRegistrar;
import com.aixpertsoft.jakartadata.core.events.EntityListeners;
import com.aixpertsoft.jakartadata.core.events.EntityListeners.Delivery;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

/**
 * The rules of the wizards and of what they know, as entity listeners: validations in the transaction (a violation is
 * a 422 and rolls back), and a log after the commit. Registered at start-up.
 */
@ApplicationScoped
public class WizardRules implements EntityListenerRegistrar {

    private static final System.Logger LOG = System.getLogger(WizardRules.class.getName());

    static final int MAX_FAVOURITES = 3;

    /** schoolStatusFlow: the allowed changes of SchoolStatus. */
    private static final Map<SchoolStatus, Set<SchoolStatus>> TRANSITIONS = Map.of(
            SchoolStatus.ENROLLED, Set.of(SchoolStatus.GRADUATED, SchoolStatus.EXPELLED),
            SchoolStatus.EXPELLED, Set.of(SchoolStatus.ENROLLED),
            SchoolStatus.GRADUATED, Set.of());

    @Inject
    WizardSpellDao wizardSpells;

    @Override
    public void register(EntityListeners listeners) {
        listeners.onCreated(Wizard.class, "newWizardIsEnrolled", e -> {
            if (e.entity().getSchoolStatus() != SchoolStatus.ENROLLED) {
                throw new RuleViolation("schoolStatusFlow", "A new wizard is ENROLLED, not " + e.entity().getSchoolStatus());
            }
            check(e.entity());
        });
        listeners.onUpdated(Wizard.class, "schoolStatusFlow", e -> {
            checkTransition(e.entity(), e.changes());
            check(e.entity());
        });
        listeners.onCreated(WizardSpell.class, "wizardSpellRules", e -> checkLink(e.entity()));
        listeners.onUpdated(WizardSpell.class, "wizardSpellRules", e -> {
            if (e.changes().changed("favourite") || e.changes().changed("acquiredOn")) checkLink(e.entity());
        });
        listeners.onCommitted(Wizard.class, "logRename", Delivery.ASYNC, WizardRules::logRename);
    }

    /** schoolStatusFlow and graduatesKeepTheirHouse: against the values before the update. */
    private static void checkTransition(Wizard wizard, Changes changes) {
        if (changes.changed("schoolStatus")) {
            SchoolStatus from = (SchoolStatus) changes.before("schoolStatus");
            SchoolStatus to = (SchoolStatus) changes.after("schoolStatus");
            if (!TRANSITIONS.get(from).contains(to)) {
                throw new RuleViolation("schoolStatusFlow", "SchoolStatus cannot change from " + from + " to " + to);
            }
        }
        Object statusBefore = changes.changed("schoolStatus") ? changes.before("schoolStatus") : wizard.getSchoolStatus();
        if (changes.changed("house") && statusBefore == SchoolStatus.GRADUATED) {
            throw new RuleViolation("graduatesKeepTheirHouse", "A graduate keeps their house");
        }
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

    /**
     * acquiredNotInFuture, and at most 3 favourite spells per wizard. The listener runs after the DAO has flushed: the
     * count sees this link too.
     */
    private void checkLink(WizardSpell link) {
        if (link.getAcquiredOn() != null && link.getAcquiredOn().isAfter(LocalDate.now())) {
            throw new RuleViolation("acquiredNotInFuture", "AcquiredOn is in the future");
        }
        if (!link.isFavourite()) return;
        if (wizardSpells.countFavourites(link.getWizard().getId()) > MAX_FAVOURITES) {
            throw new RuleViolation("maxFavourites", "A wizard has at most " + MAX_FAVOURITES + " favourite spells");
        }
    }

    /** After the commit, in another thread: a wizard was renamed. */
    private static void logRename(EntityCommitted<Wizard> e) {
        if (e.kind() == EntityCommitted.Kind.UPDATED && e.changes().changed("name")) {
            LOG.log(System.Logger.Level.INFO, "Wizard {0} renamed: {1} -> {2} (thread {3})", e.entity().getId(),
                    e.changes().before("name"), e.changes().after("name"), Thread.currentThread().getName());
        }
    }
}
