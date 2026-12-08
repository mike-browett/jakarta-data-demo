package com.aixpertsoft.hogwarts.repository.entity.base;

import com.aixpertsoft.hogwarts.entity.House;

import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Find;

import java.util.Optional;
import java.util.UUID;

/**
 * GENERATED (generation gap): what every object's repository has. {@link com.aixpertsoft.hogwarts.repository.entity.HouseRepository HouseRepository} is the repository and ours.
 *
 * <p>CrudRepository brings insert, update, save, delete, findById (by the primary key objNr), findAll. The API key is
 * the UUID {@code id}: found with {@code @Find}, whose parameter names are attribute names.
 */
public interface HouseRepositoryBase extends CrudRepository<House, Long> {

    /** The API key. */
    @Find
    Optional<House> byId(UUID id);

    /** A unique attribute. */
    @Find
    Optional<House> byName(String name);

    /** A page of houses, in an order given at run time (e.g. from the query string). */
    @Find
    Page<House> paged(PageRequest pageRequest, Order<House> order);

    /** Deletes by the API key; returns how many were deleted (0 or 1). */
    @Delete
    long removeById(@By("id") UUID id);
}
