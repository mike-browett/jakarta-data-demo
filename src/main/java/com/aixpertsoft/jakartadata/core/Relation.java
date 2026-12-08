package com.aixpertsoft.jakartadata.core;

import jakarta.persistence.metamodel.SingularAttribute;

/**
 * A relation of the model, read from the entity that holds its references: the link of a many-to-many relation (with
 * the attributes of its own), or the child of a one-to-many relation. Described once, with the static metamodel; the
 * {@link RelationDao} reads every relation, in both directions, with the same code.
 *
 * <pre>
 * Relation.manyToMany(WizardSpell.class, WizardSpellBase_.wizard, WizardSpellBase_.spell)  // Wizard.spells
 * Relation.oneToMany(Wizard.class, WizardBase_.house)                                     // House.members
 * </pre>
 *
 * @param link   the entity read: the link (M:N), or the child (1:N)
 * @param owner  the reference to the object whose relation it is (the wizard of Wizard.spells)
 * @param target the other end, fetched with the link (M:N); none for a one-to-many relation (the child is the target)
 */
public record Relation<L extends DataObject, O extends DataObject, T extends DataObject>(
        Class<L> link, SingularAttribute<? super L, O> owner, SingularAttribute<? super L, T> target) {

    public Relation {
        if (owner == null) {
            throw new IllegalStateException("The metamodel of " + link.getSimpleName() + " is not initialised yet");
        }
    }

    /** A many-to-many relation through a link entity, seen from the owner's end. */
    public static <L extends DataObject, O extends DataObject, T extends DataObject> Relation<L, O, T> manyToMany(
            Class<L> link, SingularAttribute<? super L, O> owner, SingularAttribute<? super L, T> target) {
        return new Relation<>(link, owner, target);
    }

    /** A one-to-many relation, seen from the parent: the children that reference it. */
    public static <C extends DataObject, P extends DataObject> Relation<C, P, C> oneToMany(
            Class<C> child, SingularAttribute<? super C, P> parent) {
        return new Relation<>(child, parent, null);
    }

    /** The same many-to-many relation, seen from the other end (Spell.casters for Wizard.spells). */
    public Relation<L, T, O> reverse() {
        if (target == null) throw new UnsupportedOperationException("A one-to-many relation is read from its parent");
        return new Relation<>(link, target, owner);
    }
}
