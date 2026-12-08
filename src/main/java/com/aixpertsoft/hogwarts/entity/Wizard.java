package com.aixpertsoft.hogwarts.entity;

import com.aixpertsoft.hogwarts.entity.base.WizardBase;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/** A wizard. Ours (generation gap); the columns are in {@link WizardBase}. */
@Entity
@Table(name = "magical_person")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", length = 20)
@DiscriminatorValue("WIZARD")
public class Wizard extends WizardBase {
}
