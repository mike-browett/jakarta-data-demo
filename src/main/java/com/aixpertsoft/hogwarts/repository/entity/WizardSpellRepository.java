package com.aixpertsoft.hogwarts.repository.entity;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.repository.views.dto.CasterRelationViewRow;
import com.aixpertsoft.hogwarts.repository.views.dto.KnownSpellRelationViewRow;

import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** The many-to-many relation WizardSpell (an entity: it has attributes). */
@Repository
public interface WizardSpellRepository extends CrudRepository<WizardSpell, Long> {

    @Query("where wizard.id = :wizardId and spell.id = :spellId")
    Optional<WizardSpell> link(UUID wizardId, UUID spellId);

    /** The spells of many wizards in one query. */
    @Query("select ws.wizard.id, s.id, s.name, s.category, ws.level, ws.favourite, ws.acquiredOn from WizardSpell ws join ws.spell s"
            + " where ws.wizard.id in :wizardIds order by ws.wizard.id, ws.favourite desc, ws.level desc, s.name")
    List<KnownSpellRelationViewRow> knownBy(Collection<UUID> wizardIds);

    /** The casters of many spells in one query. */
    @Query("select ws.spell.id, w.id, w.name, ws.level, ws.favourite, ws.acquiredOn from WizardSpell ws join ws.wizard w"
            + " where ws.spell.id in :spellIds order by ws.spell.id, ws.level desc, w.name")
    List<CasterRelationViewRow> castersOf(Collection<UUID> spellIds);

    /** A bulk delete names entities, not paths: no join in a delete or update statement. */
    @Query("delete from WizardSpell where wizard = :wizard and spell = :spell")
    int unlink(Wizard wizard, Spell spell);

    /** The delete rule cascadeLinks of WizardSpell: a wizard's links go with the wizard. */
    @Query("delete from WizardSpell where wizard = :wizard")
    int unlinkAll(Wizard wizard);

    @Query("select count(ws) from WizardSpell ws where ws.spell.id = :spellId")
    long countCasters(UUID spellId);
}
