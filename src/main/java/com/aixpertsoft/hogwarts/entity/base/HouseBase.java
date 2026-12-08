package com.aixpertsoft.hogwarts.entity.base;

import com.aixpertsoft.jakartadata.core.DataObject;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.SequenceGenerator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * GENERATED (generation gap): the columns of a house. {@link com.aixpertsoft.hogwarts.entity.House House} is the entity and ours; this class would be
 * rewritten by the generator at every model change.
 *
 * <p>Keys as in our models: the primary key is a sequence number ({@code objnr}, allocation 50), the API key a UUID
 * ({@code id}), unique.
 */
@MappedSuperclass
/*
 * The queries (JPQL, named): checked at compile time by Hibernate's annotation processor, which also writes their
 * names as constants (HouseBase_.QUERY_...). The DAOs run them.
 */
@NamedQueries({
        @NamedQuery(name = "House.byName",
                query = "select h from House h where h.name = :name"),
        @NamedQuery(name = "view.houseRoster",
                query = "select new com.aixpertsoft.hogwarts.dao.views.dto.HouseRosterViewRow(h.id, h.name, h.founder,"
                        + " h.animal, count(w)) from House h left join Wizard w on w.house = h group by h.id, h.name,"
                        + " h.founder, h.animal order by h.name")
})
@SequenceGenerator(sequenceName = "house_seq", allocationSize = 50)
public abstract class HouseBase extends DataObject {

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
}
