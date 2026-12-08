package com.aixpertsoft.hogwarts.entity;

import com.aixpertsoft.hogwarts.entity.base.SpellBase;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** A spell. Ours (generation gap); the columns are in {@link SpellBase}. */
@Entity
@Table(name = "spell")
public class Spell extends SpellBase {
}
