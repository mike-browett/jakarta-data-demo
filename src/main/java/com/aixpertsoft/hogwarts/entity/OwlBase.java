package com.aixpertsoft.hogwarts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** GENERATED (generation gap): the columns of an owl; {@link Owl} is the entity. */
@MappedSuperclass
public abstract class OwlBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "owl_seq")
    @SequenceGenerator(name = "owl_seq", sequenceName = "owl_seq", allocationSize = 50)
    @Column(name = "objnr")
    private Long objNr;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID id = UUID.randomUUID();

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, unique = true, length = 60)
    private String name;

    /** A value of the list OwlBreed. */
    @NotBlank
    @Size(max = 40)
    @Column(nullable = false, length = 40)
    private String breed;

    @Size(max = 60)
    @Column(length = 60)
    private String plumage;

    @Min(0)
    private Integer deliveries = 0;

    @Pattern(regexp = "ACME-[A-Z]{1,15}")
    @Column(name = "ring_number", unique = true, length = 20)
    private String ringNumber;

    /** Default: today (set in {@link Owl#Owl()}). */
    @NotNull
    @Column(name = "adopted_on", nullable = false)
    private LocalDate adoptedOn;

    @Column(name = "last_seen")
    private Instant lastSeen;

    /** The relation WizardOwls: the owl's owner. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_objnr")
    private Wizard owner;

    @Version
    @Column(name = "change_count", nullable = false)
    private long changeCount;

    public Long getObjNr() { return objNr; }
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public String getPlumage() { return plumage; }
    public void setPlumage(String plumage) { this.plumage = plumage; }
    public Integer getDeliveries() { return deliveries; }
    public void setDeliveries(Integer deliveries) { this.deliveries = deliveries; }
    public String getRingNumber() { return ringNumber; }
    public void setRingNumber(String ringNumber) { this.ringNumber = ringNumber; }
    public LocalDate getAdoptedOn() { return adoptedOn; }
    public void setAdoptedOn(LocalDate adoptedOn) { this.adoptedOn = adoptedOn; }
    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }
    public Wizard getOwner() { return owner; }
    public void setOwner(Wizard owner) { this.owner = owner; }
    public long getChangeCount() { return changeCount; }
    public void setChangeCount(long changeCount) { this.changeCount = changeCount; }
}
