package com.aixpertsoft.hogwarts.entity;

import com.aixpertsoft.hogwarts.entity.base.HouseBase;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * A Hogwarts house. Ours (generation gap): created once by the generator, then never touched; the columns are in
 * {@link HouseBase}. Hand-written logic goes here.
 *
 * <p>No collection of members: a house's wizards are read with {@code WizardDao.queries().membersOf(houseIds)}, for
 * many houses in one query.
 */
@Entity
@Table(name = "house")
public class House extends HouseBase {
}
