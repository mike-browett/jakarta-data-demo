package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wand;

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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * GENERATED (generation gap): the columns of a wizard; {@link com.aixpertsoft.hogwarts.entity.Wizard Wizard} is the entity. Wizards and professors share the
 * table magical_person (single table inheritance, discriminator column "type").
 */
@MappedSuperclass
public abstract class WizardBase {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "magical_person_seq")
    @SequenceGenerator(name = "magical_person_seq", sequenceName = "magical_person_seq", allocationSize = 50)
    @Column(name = "objnr")
    private Long objNr;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID id = UUID.randomUUID();

    /** WIZARD or PROFESSOR: the discriminator, read only (Hibernate writes it from the class). */
    @Column(name = "type", insertable = false, updatable = false)
    private String type;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Min(1000)
    @Max(2100)
    @Column(name = "year_of_birth")
    private Integer yearOfBirth;

    @Column(name = "enrolled_on")
    private LocalDate enrolledOn;

    /** A value of the list PatronusForm. */
    @Size(max = 40)
    @Column(length = 40)
    private String patronus;

    /** An object attribute: one jsonb column. */
    @JdbcTypeCode(SqlTypes.JSON)
    private Wand wand;

    /** A free JSON attribute. */
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> trunk;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "school_status", nullable = false, length = 20)
    private SchoolStatus schoolStatus = SchoolStatus.ENROLLED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "house_objnr")
    private House house;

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
    public String getType() { return type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getYearOfBirth() { return yearOfBirth; }
    public void setYearOfBirth(Integer yearOfBirth) { this.yearOfBirth = yearOfBirth; }
    public LocalDate getEnrolledOn() { return enrolledOn; }
    public void setEnrolledOn(LocalDate enrolledOn) { this.enrolledOn = enrolledOn; }
    public String getPatronus() { return patronus; }
    public void setPatronus(String patronus) { this.patronus = patronus; }
    public Wand getWand() { return wand; }
    public void setWand(Wand wand) { this.wand = wand; }
    public Map<String, Object> getTrunk() { return trunk; }
    public void setTrunk(Map<String, Object> trunk) { this.trunk = trunk; }
    public SchoolStatus getSchoolStatus() { return schoolStatus; }
    public void setSchoolStatus(SchoolStatus schoolStatus) { this.schoolStatus = schoolStatus; }
    public House getHouse() { return house; }
    public void setHouse(House house) { this.house = house; }
    public Instant getCreationDate() { return creationDate; }
    public Instant getModificationDate() { return modificationDate; }
    public long getChangeCount() { return changeCount; }
    public void setChangeCount(long changeCount) { this.changeCount = changeCount; }
}
