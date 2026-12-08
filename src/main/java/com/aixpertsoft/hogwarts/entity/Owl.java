package com.aixpertsoft.hogwarts.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

/** An owl (from the Acme overlay, here an ordinary entity). Ours (generation gap); the columns are in {@link OwlBase}. */
@Entity
@Table(name = "owl")
public class Owl extends OwlBase {

    /** The defaults of the model: adopted today, last seen now (a client that sends a value replaces them). */
    public Owl() {
        setAdoptedOn(LocalDate.now());
        setLastSeen(Instant.now());
    }
}
