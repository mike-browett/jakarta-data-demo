package com.aixpertsoft.hogwarts.repository;

import com.aixpertsoft.hogwarts.entity.Owl;
import com.aixpertsoft.hogwarts.view.OwlRow;
import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Delete;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** GENERATED (generation gap): the owls' repository methods; {@link OwlRepository} is ours. */
public interface OwlRepositoryBase extends CrudRepository<Owl, Long> {

    @Find
    Optional<Owl> byId(UUID id);

    @Query("from Owl o left join fetch o.owner where o.id = :id")
    Optional<Owl> withOwner(UUID id);

    @Query("from Owl o left join fetch o.owner")
    Page<Owl> paged(PageRequest pageRequest, Order<Owl> order);

    /** The relation WizardOwls for many wizards in one query, e.g. all owls of a page of wizards. */
    @Query("select o.owner.id, o.id, o.name, o.breed, o.deliveries from Owl o where o.owner.id in :ownerIds order by o.owner.id, o.name")
    List<OwlRow> ownedBy(Collection<UUID> ownerIds);

    @Query("select count(o) from Owl o where o.owner.id = :ownerId")
    long countOwnedBy(UUID ownerId);

    @Delete
    long removeById(@By("id") UUID id);
}
