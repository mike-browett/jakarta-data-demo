package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.dao.SpellDao;
import com.aixpertsoft.hogwarts.dao.WizardSpellDao;
import com.aixpertsoft.hogwarts.dao.views.dto.CasterRelationViewRow;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity.base.SpellBase_;
import com.aixpertsoft.hogwarts.rest.dto.SpellDTO;
import com.aixpertsoft.hogwarts.rest.dto.SpellRequests;
import com.aixpertsoft.jakartadata.core.NotFound;
import com.aixpertsoft.jakartadata.core.Paging;
import com.aixpertsoft.jakartadata.core.Rows;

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
@Transactional
public class SpellResource {

    private static final Set<String> SORTABLE = Set.of("name", "incantation", "category", "difficulty", "taughtInYear");

    @Inject
    SpellDao spells;

    @Inject
    WizardSpellDao wizardSpells;

    @GET
    public Paging.PageDTO<SpellDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        Paging.Result<Spell> result = spells.page(Paging.request(page, size),
                Paging.order(sort, SORTABLE, Paging.Sort.asc(SpellBase_.name)));
        Map<UUID, List<CasterRelationViewRow>> casters = Rows.include(include, Set.of("casters")).contains("casters")
                ? Rows.byParent(wizardSpells.castersOf(result.items().stream().map(Spell::getId).toList()), CasterRelationViewRow::spellId)
                : null;
        return Paging.dto(result, s -> SpellDTO.of(s, casters == null ? null : casters.getOrDefault(s.getId(), List.of())));
    }

    /** {@code @Find} with one parameter and an order given at run time: GET /api/spells/category/CHARM?sort=-difficulty */
    @GET
    @Path("category/{category}")
    public List<SpellDTO> byCategory(@PathParam("category") SpellCategory category, @QueryParam("sort") String sort) {
        var order = Paging.order(sort, SORTABLE, Paging.Sort.asc(SpellBase_.name));
        return spells.byCategory(category, order).stream().map(s -> SpellDTO.of(s, null)).toList();
    }

    @GET
    @Path("{id}")
    public SpellDTO get(@PathParam("id") UUID id) {
        return SpellDTO.of(spells.find(id), wizardSpells.castersOf(List.of(id)));
    }

    /** The alternate key byIncantation: GET /api/spells/by/incantation/Lumos */
    @GET
    @Path("by/incantation/{incantation}")
    public SpellDTO byIncantation(@PathParam("incantation") String incantation) {
        Spell spell = spells.byIncantation(incantation)
                .orElseThrow(() -> new NotFound("No spell with the incantation " + incantation));
        return SpellDTO.of(spell, null);
    }

    @POST
    public Response create(@Valid SpellRequests.Create input, @Context UriInfo uri) {
        Spell spell = new Spell();
        input.applyTo(spell);
        spell = spells.insert(spell);
        return Response.created(uri.getAbsolutePathBuilder().path(spell.getId().toString()).build())
                .entity(SpellDTO.of(spell, null)).build();
    }

    @PUT
    @Path("{id}")
    public SpellDTO update(@PathParam("id") UUID id, @Valid SpellRequests.Update input) {
        return SpellDTO.of(spells.update(id, input.changeCount(), input::applyTo), null);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        spells.delete(id);
    }

    /** A bulk update (@HQL "update ..."): POST /api/spells/harder?category=CHARM. Returns how many changed. */
    @POST
    @Path("harder")
    public Map<String, Integer> harder(@QueryParam("category") SpellCategory category) {
        return Map.of("changed", spells.makeHarder(category));
    }
}
