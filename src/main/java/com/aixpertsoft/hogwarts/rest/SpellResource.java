package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.Spell;
import com.aixpertsoft.hogwarts.entity.SpellCategory;
import com.aixpertsoft.hogwarts.entity._SpellBase;
import com.aixpertsoft.hogwarts.repository.SpellRepository;
import com.aixpertsoft.hogwarts.repository.WizardRepository;
import com.aixpertsoft.hogwarts.repository.WizardSpellRepository;
import com.aixpertsoft.hogwarts.service.NotFound;
import com.aixpertsoft.hogwarts.service.RuleViolation;
import com.aixpertsoft.hogwarts.service.SpellService;
import com.aixpertsoft.hogwarts.view.CasterRow;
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
    WizardRepository wizards;

    @Inject
    WizardSpellRepository wizardSpells;

    @Inject
    SpellService service;

    @GET
    public Paging.PageDto<SpellDto> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        Page<Spell> result = spells.paged(Paging.request(page, size), Paging.order(sort, SORTABLE, _SpellBase.name.asc()));
        Map<UUID, List<CasterRow>> casters = Rows.include(include, Set.of("casters")).contains("casters")
                ? Rows.byParent(wizardSpells.castersOf(result.content().stream().map(Spell::getId).toList()), CasterRow::spellId)
                : null;
        return Paging.dto(result, s -> SpellDto.of(s, inventor(s), casters == null ? null : casters.getOrDefault(s.getId(), List.of())));
    }

    /** @Find with one parameter, ANDed with a dynamic order: GET /api/spells/category/CHARM?sort=-difficulty */
    @GET
    @Path("category/{category}")
    public List<SpellDto> byCategory(@PathParam("category") SpellCategory category, @QueryParam("sort") String sort) {
        Order<Spell> order = Paging.order(sort, SORTABLE, _SpellBase.name.asc());
        return spells.byCategory(category, order).stream().map(s -> SpellDto.of(s, null, null)).toList();
    }

    @GET
    @Path("{id}")
    public SpellDto get(@PathParam("id") UUID id) {
        Spell spell = service.find(id);
        return SpellDto.of(spell, inventor(spell), wizardSpells.castersOf(List.of(id)));
    }

    /** The alternate key byIncantation: GET /api/spells/by/incantation/Lumos */
    @GET
    @Path("by/incantation/{incantation}")
    public SpellDto byIncantation(@PathParam("incantation") String incantation) {
        Spell spell = spells.byIncantation(incantation).orElseThrow(() -> new NotFound("No spell with the incantation " + incantation));
        return SpellDto.of(spell, null, null);
    }

    @POST
    public Response create(@Valid SpellInput input, @Context UriInfo uri) {
        Spell spell = new Spell();
        apply(input, spell);
        spell = service.create(spell);
        return Response.created(uri.getAbsolutePathBuilder().path(spell.getId().toString()).build())
                .entity(SpellDto.of(spell, inventor(spell), null)).build();
    }

    @PUT
    @Path("{id}")
    public SpellDto update(@PathParam("id") UUID id, @Valid SpellInput input) {
        Spell spell = service.update(id, Rows.changeCount(input.changeCount()), s -> apply(input, s));
        return SpellDto.of(spell, inventor(spell), null);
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

    private void apply(SpellInput input, Spell s) {
        s.setName(input.name());
        s.setIncantation(input.incantation());
        s.setCategory(input.category());
        s.setUnforgivable(input.unforgivable());
        s.setDifficulty(input.difficulty() == null ? 1 : input.difficulty());
        s.setTaughtInYear(input.taughtInYear() == null ? 1 : input.taughtInYear());
        s.setInventedBy(input.inventedBy() == null ? null
                : wizards.byId(input.inventedBy()).orElseThrow(() -> new RuleViolation("unknownWizard", "No wizard " + input.inventedBy())));
    }

    private static UUID inventor(Spell s) {
        return s.getInventedBy() == null ? null : s.getInventedBy().getId();
    }
}
