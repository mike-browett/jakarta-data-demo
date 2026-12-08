package com.aixpertsoft.hogwarts.service;

import com.aixpertsoft.hogwarts.entity.Owl;
import com.aixpertsoft.hogwarts.repository.OwlRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Objects;
import java.util.UUID;

/** The owls' behaviour: the custom validation ownerOwlLimit (at most 2 owls per owner). */
@RequestScoped
@Transactional
public class OwlService {

    static final int MAX_OWLS_PER_OWNER = 2;

    @Inject
    OwlRepository owls;

    public Owl find(UUID id) {
        return owls.withOwner(id).orElseThrow(() -> new NotFound("Owl", id));
    }

    public Owl create(Owl owl) {
        checkOwner(owl, null);
        return owls.insert(owl);
    }

    public Owl update(UUID id, long changeCount, java.util.function.Consumer<Owl> change) {
        Owl owl = find(id);
        UUID oldOwner = owl.getOwner() == null ? null : owl.getOwner().getId();
        owl.setChangeCount(changeCount);
        change.accept(owl);
        checkOwner(owl, oldOwner);
        return owls.update(owl);
    }

    public void delete(UUID id) {
        if (owls.removeById(id) == 0) throw new NotFound("Owl", id);
    }

    public void delivered(UUID id) {
        if (owls.delivered(id) == 0) throw new NotFound("Owl", id);
    }

    private void checkOwner(Owl owl, UUID oldOwner) {
        if (owl.getOwner() == null || Objects.equals(owl.getOwner().getId(), oldOwner)) return;
        if (owls.countOwnedBy(owl.getOwner().getId()) >= MAX_OWLS_PER_OWNER) {
            throw new RuleViolation("ownerOwlLimit", owl.getOwner().getName() + " has " + MAX_OWLS_PER_OWNER + " owls already");
        }
    }
}
