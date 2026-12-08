package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.dao.SpellDao;
import com.aixpertsoft.hogwarts.dao.base.HogwartsRelations;
import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.entity.base.SpellBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardSpellBase_;
import com.aixpertsoft.hogwarts.rest.dto.SpellCasterDTO;
import com.aixpertsoft.hogwarts.rest.dto.SpellDTO;
import com.aixpertsoft.hogwarts.rest.dto.SpellRequests;
import com.aixpertsoft.jakartadata.core.NotFound;
import com.aixpertsoft.jakartadata.core.Paging;
import com.aixpertsoft.jakartadata.core.RelationDao;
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

/**
 * /api/spells: CRUD, the alternate key byIncantation, a bulk update, the casters of a page (?include=casters), the
 * casters of one spell, paged (/spells/{id}/casters). A caster is the link's attributes and the wizard itself.
 */
@Path("spells")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Transactional
public class SpellResource {

    private static final Set<String> SORTABLE = Set.of("name", "incantation", "category", "difficulty", "taughtInYear");
    private static final Set<String> CASTERS_SORTABLE = Set.of("level", "favourite", "acquiredOn", "wizard.name",
            "wizard.yearOfBirth");

    @Inject
    SpellDao spells;

    @Inject
    RelationDao relations;

    @GET
    public Paging.PageDTO<SpellDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        Paging.Result<Spell> result = spells.page(Paging.request(page, size),
                Paging.order(sort, SORTABLE, Paging.Sort.asc(SpellBase_.name)));
        Map<UUID, List<WizardSpell>> casters = Rows.include(include, Set.of("casters")).contains("casters")
                ? relations.of(HogwartsRelations.SPELL_CASTERS, result.items().stream().map(Spell::getId).toList(), casterOrder(null))
                : null;
        return Paging.dto(result, s -> SpellDTO.of(s, casters == null ? null
                : casters.getOrDefault(s.getId(), List.of()).stream().map(SpellCasterDTO::of).toList()));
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
        return SpellDTO.of(spells.find(id), relations.list(HogwartsRelations.SPELL_CASTERS, id, casterOrder(null)).stream()
                .map(SpellCasterDTO::of).toList());
    }

    /** The relation Spell.casters, one page: ?sort=-level,wizard.name (the link's attributes and the wizard's). */
    @GET
    @Path("{id}/casters")
    public Paging.PageDTO<SpellCasterDTO> casters(@PathParam("id") UUID id, @QueryParam("page") Long page,
                                                  @QueryParam("size") Integer size, @QueryParam("sort") String sort) {
        spells.find(id);
        return Paging.dto(relations.page(HogwartsRelations.SPELL_CASTERS, id, Paging.request(page, size), casterOrder(sort)),
                SpellCasterDTO::of);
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

    /** The order of a spell's casters: the query string's, then the best first, by name. */
    private static List<Paging.Sort> casterOrder(String sort) {
        return Paging.order(sort, CASTERS_SORTABLE, Paging.Sort.desc(WizardSpellBase_.level),
                Paging.Sort.asc(WizardSpellBase_.wizard, WizardBase_.name));
    }

    /** A bulk update (@HQL "update ..."): POST /api/spells/harder?category=CHARM. Returns how many changed. */
    @POST
    @Path("harder")
    public Map<String, Integer> harder(@QueryParam("category") SpellCategory category) {
        return Map.of("changed", spells.makeHarder(category));
    }
}
