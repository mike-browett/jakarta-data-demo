package com.aixpertsoft.jakartadata.core;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * The standard attributes of every object of a model: the primary key {@code objNr} (a sequence number), the API key
 * {@code id} (a UUID), the version {@code changeCount} (optimistic locking) and the creation and modification times.
 *
 * <p>The sequence is the table's own ({@code <table>_seq}, allocation 50). {@code @GeneratedValue} names no generator:
 * each object declares its sequence with an unnamed {@code @SequenceGenerator} on its class (JPA 3.2), e.g.
 * {@code @SequenceGenerator(sequenceName = "house_seq", allocationSize = 50)}.
 */
@MappedSuperclass
public abstract class DataObject {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "objnr")
    private Long objNr;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID id = UUID.randomUUID();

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
    public Instant getCreationDate() { return creationDate; }
    public Instant getModificationDate() { return modificationDate; }
    public long getChangeCount() { return changeCount; }
    public void setChangeCount(long changeCount) { this.changeCount = changeCount; }
}
