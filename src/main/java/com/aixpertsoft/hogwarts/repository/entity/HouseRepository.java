package com.aixpertsoft.hogwarts.repository.entity;

import com.aixpertsoft.hogwarts.repository.entity.base.HouseRepositoryBase;

import jakarta.data.repository.Repository;

/**
 * The houses. Ours (generation gap): the generated methods are in {@link HouseRepositoryBase}, ours go here.
 * Hibernate's annotation processor writes the implementation (HouseRepository_) at compile time.
 */
@Repository
public interface HouseRepository extends HouseRepositoryBase {
}
