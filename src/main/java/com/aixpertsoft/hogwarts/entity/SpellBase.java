package com.aixpertsoft.hogwarts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/** GENERATED (generation gap): the columns of a spell; {@link Spell} is the entity. */
@MappedSuperclass
public abstract class SpellBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "spell_seq")
    @SequenceGenerator(name = "spell_seq", sequenceName = "spell_seq", allocationSize = 50)
    @Column(name = "objnr")
    private Long objNr;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID id = UUID.randomUUID();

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

    /** The relation SpellInventor: the wizard who invented the spell. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invented_by_objnr")
    private Wizard inventedBy;

    @CreationTimestamp
    @Column(name = "creation_date", updatable = false)
    private Instant creationDate;

    @UpdateTimestamp
    @Column(name = "modification_date")
    private Instant modificationDate;

    @Version
    @Column(name = "change_count", nullable = false)
    private long changeCount;

    public Long getObjNr() { return objNr; }
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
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
    public Wizard getInventedBy() { return inventedBy; }
    public void setInventedBy(Wizard inventedBy) { this.inventedBy = inventedBy; }
    public Instant getCreationDate() { return creationDate; }
    public Instant getModificationDate() { return modificationDate; }
    public long getChangeCount() { return changeCount; }
    public void setChangeCount(long changeCount) { this.changeCount = changeCount; }
}
