package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity.base._SpellBase;
import com.aixpertsoft.hogwarts.repository.entity.SpellRepository;
import com.aixpertsoft.hogwarts.repository.entity.WizardSpellRepository;
import com.aixpertsoft.hogwarts.repository.views.dto.CasterRelationViewRow;
import com.aixpertsoft.hogwarts.rest.dto.SpellDTO;
import com.aixpertsoft.hogwarts.rest.dto.SpellRequests;
import com.aixpertsoft.hogwarts.service.SpellService;
import com.aixpertsoft.jakartadata.core.NotFound;
import com.aixpertsoft.jakartadata.core.Paging;
import com.aixpertsoft.jakartadata.core.Rows;

import jakarta.data.Order;
import jakarta.data.page.Page;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** /api/spells: CRUD, the alternate key byIncantation, a bulk update, the casters of a page (?include=casters). */
@Path("spells")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpellResource {

    private static final Set<String> SORTABLE = Set.of("name", "incantation", "category", "difficulty", "taughtInYear");

    @Inject
    SpellRepository spells;

    @Inject
    WizardSpellRepository wizardSpells;

    @Inject
    SpellService service;

    @GET
    public Paging.PageDTO<SpellDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        Page<Spell> result = spells.paged(Paging.request(page, size), Paging.order(sort, SORTABLE, _SpellBase.name.asc()));
        Map<UUID, List<CasterRelationViewRow>> casters = Rows.include(include, Set.of("casters")).contains("casters")
                ? Rows.byParent(wizardSpells.castersOf(result.content().stream().map(Spell::getId).toList()), CasterRelationViewRow::spellId)
                : null;
        return Paging.dto(result, s -> SpellDTO.of(s, casters == null ? null : casters.getOrDefault(s.getId(), List.of())));
    }

    /** {@code @Find} with one parameter, ANDed with a dynamic order: GET /api/spells/category/CHARM?sort=-difficulty */
    @GET
    @Path("category/{category}")
    public List<SpellDTO> byCategory(@PathParam("category") SpellCategory category, @QueryParam("sort") String sort) {
        Order<Spell> order = Paging.order(sort, SORTABLE, _SpellBase.name.asc());
        return spells.byCategory(category, order).stream().map(s -> SpellDTO.of(s, null)).toList();
    }

    @GET
    @Path("{id}")
    public SpellDTO get(@PathParam("id") UUID id) {
        Spell spell = service.find(id);
        return SpellDTO.of(spell, wizardSpells.castersOf(List.of(id)));
    }

    /** The alternate key byIncantation: GET /api/spells/by/incantation/Lumos */
    @GET
    @Path("by/incantation/{incantation}")
    public SpellDTO byIncantation(@PathParam("incantation") String incantation) {
        Spell spell = spells.byIncantation(incantation).orElseThrow(() -> new NotFound("No spell with the incantation " + incantation));
        return SpellDTO.of(spell, null);
    }

    @POST
    public Response create(@Valid SpellRequests.Create input, @Context UriInfo uri) {
        Spell spell = new Spell();
        input.applyTo(spell);
        spell = service.create(spell);
        return Response.created(uri.getAbsolutePathBuilder().path(spell.getId().toString()).build())
                .entity(SpellDTO.of(spell, null)).build();
    }

    @PUT
    @Path("{id}")
    public SpellDTO update(@PathParam("id") UUID id, @Valid SpellRequests.Update input) {
        Spell spell = service.update(id, input.changeCount(), input::applyTo);
        return SpellDTO.of(spell, null);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        service.delete(id);
    }

    /** A bulk update (@Query "update ..."): POST /api/spells/harder?category=CHARM. Returns how many changed. */
    @POST
    @Path("harder")
    @Transactional
    public Map<String, Integer> harder(@QueryParam("category") SpellCategory category) {
        return Map.of("changed", spells.makeHarder(category));
    }
}
