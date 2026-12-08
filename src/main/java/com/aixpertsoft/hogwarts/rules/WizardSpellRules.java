package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.hogwarts.dao.WizardSpellDao;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.jakartadata.core.events.Validate;
import com.aixpertsoft.jakartadata.core.events.Validation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;

/** The rules of what a wizard knows, registered by an annotation: a validator before the link is written. */
@ApplicationScoped
public class WizardSpellRules {

    static final int MAX_FAVOURITES = 3;

    @Inject
    WizardSpellDao wizardSpells;

    /**
     * acquiredNotInFuture, and at most 3 favourite spells per wizard. The validator runs before the write: the count
     * is of the favourites in the database, this link not among them yet.
     */
    @Validate(WizardSpell.class)
    void check(Validation<WizardSpell> v) {
        WizardSpell link = v.entity();
        if (link.getAcquiredOn() != null && link.getAcquiredOn().isAfter(LocalDate.now())) {
            v.reject("acquiredNotInFuture", "AcquiredOn is in the future");
        }
        if (link.isFavourite() && v.newOrChanged("favourite")
                && wizardSpells.countFavourites(link.getWizard().getId()) >= MAX_FAVOURITES) {
            v.reject("maxFavourites", "A wizard has at most " + MAX_FAVOURITES + " favourite spells");
        }
    }
}
