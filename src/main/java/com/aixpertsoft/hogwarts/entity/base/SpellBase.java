package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.SequenceGenerator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** GENERATED (generation gap): the columns of a spell; {@link com.aixpertsoft.hogwarts.entity.Spell Spell} is the entity. */
@MappedSuperclass
/*
 * The queries (JPQL, named): checked at compile time by Hibernate's annotation processor, which also writes their
 * names as constants (SpellBase_.QUERY_...). The DAOs run them.
 */
@NamedQueries({
        @NamedQuery(name = "Spell.byIncantation",
                query = "select s from Spell s where s.incantation = :incantation"),
        @NamedQuery(name = "Spell.makeHarder",
                query = "update Spell s set s.difficulty = s.difficulty + 1 where s.category = :category and"
                        + " s.difficulty < 5"),
        @NamedQuery(name = "view.spellBook",
                query = "select new com.aixpertsoft.hogwarts.dao.views.dto.SpellBookViewRow(s.id, s.name, s.incantation,"
                        + " s.category, s.unforgivable, s.difficulty) from Spell s where lower(s.name) like lower(:name)"
                        + " or lower(s.incantation) like lower(:name) order by s.name, s.id"),
        @NamedQuery(name = "view.spellBook.count",
                query = "select count(s) from Spell s where lower(s.name) like lower(:name) or lower(s.incantation) like"
                        + " lower(:name)")
})
@SequenceGenerator(sequenceName = "spell_seq", allocationSize = 50)
public abstract class SpellBase extends DataObject {

    @NotBlank
    @Size(max = 80)
    @Column(nullable = false, unique = true, length = 80)
    private String name;

    /** Alternate key byIncantation. */
    @Size(max = 80)
    @Column(unique = true, length = 80)
    private String incantation;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SpellCategory category;

    @Column(nullable = false)
    private boolean unforgivable;

    @Min(1)
    @Max(5)
    private Integer difficulty = 1;

    @Min(1)
    @Max(7)
    @Column(name = "taught_in_year", nullable = false)
    private int taughtInYear = 1;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIncantation() { return incantation; }
    public void setIncantation(String incantation) { this.incantation = incantation; }
    public SpellCategory getCategory() { return category; }
    public void setCategory(SpellCategory category) { this.category = category; }
    public boolean isUnforgivable() { return unforgivable; }
    public void setUnforgivable(boolean unforgivable) { this.unforgivable = unforgivable; }
    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }
    public int getTaughtInYear() { return taughtInYear; }
    public void setTaughtInYear(int taughtInYear) { this.taughtInYear = taughtInYear; }
}
