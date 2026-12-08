package com.aixpertsoft.hogwarts.dao.base;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.entity.base.WizardBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardSpellBase_;
import com.aixpertsoft.jakartadata.core.Relation;
import com.aixpertsoft.jakartadata.core.RelationDao;

/**
 * GENERATED: the relations of the model, from both ends, as {@link Relation}s for the {@link RelationDao}. Built from
 * the static metamodel: a renamed attribute is a compile error.
 */
public final class HogwartsRelations {

    /** Wizard.spells: the spells a wizard knows, through the link WizardSpell (level, favourite, acquiredOn). */
    public static final Relation<WizardSpell, Wizard, Spell> WIZARD_SPELLS =
            Relation.manyToMany(WizardSpell.class, WizardSpellBase_.wizard, WizardSpellBase_.spell);

    /** Spell.casters: the other end of Wizard.spells. */
    public static final Relation<WizardSpell, Spell, Wizard> SPELL_CASTERS = WIZARD_SPELLS.reverse();

    /** House.members: the wizards of a house (one-to-many, Wizard.house). */
    public static final Relation<Wizard, House, Wizard> HOUSE_MEMBERS = Relation.oneToMany(Wizard.class, WizardBase_.house);

    private HogwartsRelations() {
    }
}
