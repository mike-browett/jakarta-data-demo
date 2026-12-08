package com.aixpertsoft.hogwarts.dao;

import com.aixpertsoft.hogwarts.dao.base.HogwartsRelations;
import com.aixpertsoft.hogwarts.dao.base.WizardDaoBase;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.jakartadata.core.RelationDao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

/**
 * The wizards' DAO (professors included). Ours (generation gap): the generated part is {@link WizardDaoBase}. The
 * validations of a wizard are entity listeners (rules/WizardRules); here what happens before a write.
 */
@ApplicationScoped
public class WizardDao extends WizardDaoBase {

    @Inject
    WizardSpellDao wizardSpells;

    @Inject
    RelationDao relations;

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
        for (WizardSpell link : relations.list(HogwartsRelations.WIZARD_SPELLS, wizard.getId(), List.of())) {
            wizardSpells.delete(link);
        }
    }

    /** The "before" handler tidyNames: no leading, trailing or repeated spaces. */
    private static void tidyNames(Wizard wizard) {
        if (wizard.getName() != null) wizard.setName(wizard.getName().trim().replaceAll("\s+", " "));
    }
}
