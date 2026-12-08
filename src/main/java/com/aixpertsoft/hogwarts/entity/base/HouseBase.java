package com.aixpertsoft.hogwarts.entity.base;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * GENERATED (generation gap): the columns of a house. {@link com.aixpertsoft.hogwarts.entity.House House} is the entity and ours; this class would be
 * rewritten by the generator at every model change.
 *
 * <p>Keys as in our models: the primary key is a sequence number ({@code objnr}, allocation 50), the API key a UUID
 * ({@code id}), unique.
 */
@MappedSuperclass
public abstract class HouseBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "house_seq")
    @SequenceGenerator(name = "house_seq", sequenceName = "house_seq", allocationSize = 50)
    @Column(name = "objnr")
    private Long objNr;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID id = UUID.randomUUID();

    @NotBlank
    @Size(max = 40)
    @Column(nullable = false, unique = true, length = 40)
    private String name;

    @Size(max = 120)
    @Column(length = 120)
    private String founder;

    /** A value of the list HouseAnimal (LION, EAGLE, BADGER, SNAKE). */
    @Size(max = 40)
    @Column(length = 40)
    private String animal;

    @Size(max = 60)
    @Column(length = 60)
    private String colors;

    @Size(max = 80)
    @Column(length = 80)
    private String ghost;

    @Version
    @Column(name = "change_count", nullable = false)
    private long changeCount;

    public Long getObjNr() { return objNr; }
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFounder() { return founder; }
    public void setFounder(String founder) { this.founder = founder; }
    public String getAnimal() { return animal; }
    public void setAnimal(String animal) { this.animal = animal; }
    public String getColors() { return colors; }
    public void setColors(String colors) { this.colors = colors; }
    public String getGhost() { return ghost; }
    public void setGhost(String ghost) { this.ghost = ghost; }
    public long getChangeCount() { return changeCount; }
    public void setChangeCount(long changeCount) { this.changeCount = changeCount; }
}
