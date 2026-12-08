package com.aixpertsoft.hogwarts.dao;

import com.aixpertsoft.hogwarts.dao.base.WizardDaoBase;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * The wizards' DAO (professors included). Ours (generation gap): the generated part is {@link WizardDaoBase}. The
 * validations of a wizard are entity listeners (rules/WizardRules); here what happens before a write.
 */
@ApplicationScoped
public class WizardDao extends WizardDaoBase {

    @Inject
    WizardSpellDao wizardSpells;

    @Override
    protected void beforeInsert(Wizard wizard) {
        tidyNames(wizard);
    }

    @Override
    protected void beforeUpdate(Wizard wizard) {
        tidyNames(wizard);
    }

    /**
     * The delete rule of WizardSpell, cascadeLinks: a wizard's links go with the wizard. One by one, through the DAO,
     * so that their listeners run (a bulk delete would be one statement, without events).
     */
    @Override
    protected void beforeDelete(Wizard wizard) {
        for (WizardSpell link : wizardSpells.linksOf(wizard.getId())) {
            wizardSpells.delete(link);
        }
    }

    /** The "before" handler tidyNames: no leading, trailing or repeated spaces. */
    private static void tidyNames(Wizard wizard) {
        if (wizard.getName() != null) wizard.setName(wizard.getName().trim().replaceAll("\s+", " "));
    }
}
