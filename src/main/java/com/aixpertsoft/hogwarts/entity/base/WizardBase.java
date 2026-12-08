package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wand;
import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.SequenceGenerator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Map;

/**
 * GENERATED (generation gap): the columns of a wizard; {@link com.aixpertsoft.hogwarts.entity.Wizard Wizard} is the entity. Wizards and professors share the
 * table magical_person (single table inheritance, discriminator column "type").
 */
@MappedSuperclass
/*
 * The queries (JPQL, named): checked at compile time by Hibernate's annotation processor, which also writes their
 * names as constants (WizardBase_.QUERY_...). The DAOs run them.
 */
@NamedQueries({
        @NamedQuery(name = "Wizard.membersOf",
                query = "select new com.aixpertsoft.hogwarts.dao.views.dto.MemberRelationViewRow(w.house.id, w.id,"
                        + " w.type, w.name, w.schoolStatus) from Wizard w where w.house.id in :houseIds order by"
                        + " w.house.id, w.name"),
        @NamedQuery(name = "Wizard.countMembers",
                query = "select count(w) from Wizard w where w.house.id = :houseId"),
        @NamedQuery(name = "Wizard.professorsBySubject",
                query = "select p from Professor p where p.subject = :subject order by p.name"),
        @NamedQuery(name = "view.wizardOverview",
                query = "select new com.aixpertsoft.hogwarts.dao.views.dto.WizardOverviewViewRow(w.id, w.type, w.name,"
                        + " w.yearOfBirth, w.enrolledOn, w.patronus, w.schoolStatus, h.name) from Wizard w left join"
                        + " w.house h where lower(w.name) like lower(:name) order by w.name, w.id"),
        @NamedQuery(name = "view.wizardOverview.count",
                query = "select count(w) from Wizard w where lower(w.name) like lower(:name)")
})
@SequenceGenerator(sequenceName = "magical_person_seq", allocationSize = 50)
public abstract class WizardBase extends DataObject {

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
}
