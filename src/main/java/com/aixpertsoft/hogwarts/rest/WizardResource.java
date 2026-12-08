package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.WizardSpell;
import com.aixpertsoft.hogwarts.entity.base.SpellBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardSpellBase_;
import com.aixpertsoft.hogwarts.dao.HouseDao;
import com.aixpertsoft.hogwarts.dao.base.HogwartsRelations;
import com.aixpertsoft.hogwarts.dao.SpellDao;
import com.aixpertsoft.hogwarts.dao.WizardDao;
import com.aixpertsoft.hogwarts.dao.WizardSpellDao;
import com.aixpertsoft.hogwarts.rest.dto.WizardDTO;
import com.aixpertsoft.hogwarts.rest.dto.WizardRequests;
import com.aixpertsoft.hogwarts.rest.dto.WizardSpellDTO;
import com.aixpertsoft.hogwarts.rest.dto.WizardSpellRequests;
import com.aixpertsoft.jakartadata.core.Paging;
import com.aixpertsoft.jakartadata.core.RelationDao;
import com.aixpertsoft.jakartadata.core.Rows;
import com.aixpertsoft.jakartadata.core.RuleViolation;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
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
 * /api/wizards: wizards and professors. A page of wizards with their spells costs four queries (count, page,
 * spells, houses), whatever the page size (?include=spells); /wizards/{id}/spells pages the spells of one wizard. A spell
 * of a wizard is the link's attributes and the spell itself.
 */
@Path("wizards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Transactional
public class WizardResource {

    private static final Set<String> SORTABLE = Set.of("name", "yearOfBirth", "enrolledOn", "schoolStatus", "type");
    private static final Set<String> SPELLS_SORTABLE = Set.of("level", "favourite", "acquiredOn", "spell.name",
            "spell.category", "spell.difficulty");

    @Inject
    WizardDao wizards;

    @Inject
    HouseDao houses;

    @Inject
    SpellDao spells;

    @Inject
    WizardSpellDao wizardSpells;

    @Inject
    RelationDao relations;

    @GET
    public Paging.PageDTO<WizardDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                          @QueryParam("sort") String sort, @QueryParam("include") String include) {
        Paging.Result<Wizard> result = wizards.page(Paging.request(page, size),
                Paging.order(sort, SORTABLE, Paging.Sort.asc(WizardBase_.name)));
        return Paging.dto(result, withRelations(result.items(), include));
    }

    @GET
    @Path("{id}")
    public WizardDTO get(@PathParam("id") UUID id) {
        return WizardDTO.of(wizards.find(id), spellsOf(id));
    }

    @POST
    public Response create(@Valid WizardRequests.Create input, @Context UriInfo uri) {
        Wizard wizard = input.professor() ? new Professor() : new Wizard();
        apply(input, wizard);
        wizard = wizards.insert(wizard);
        return Response.created(uri.getAbsolutePathBuilder().path(wizard.getId().toString()).build())
                .entity(WizardDTO.of(wizard, null)).build();
    }

    @PUT
    @Path("{id}")
    public WizardDTO update(@PathParam("id") UUID id, @Valid WizardRequests.Update input) {
        return WizardDTO.of(wizards.update(id, input.changeCount(), w -> apply(input, w)), null);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        wizards.delete(id);
    }

    /** The relation Wizard.spells, one page: ?sort=-favourite,spell.name (the link's attributes and the spell's). */
    @GET
    @Path("{id}/spells")
    public Paging.PageDTO<WizardSpellDTO> spells(@PathParam("id") UUID id, @QueryParam("page") Long page,
                                                @QueryParam("size") Integer size, @QueryParam("sort") String sort) {
        wizards.find(id);
        return Paging.dto(relations.page(HogwartsRelations.WIZARD_SPELLS, id, Paging.request(page, size), spellOrder(sort)),
                WizardSpellDTO::of);
    }

    /** The relation WizardSpell: learn a spell (or change its level), forget it. */
    @POST
    @Path("{id}/spells")
    public List<WizardSpellDTO> learn(@PathParam("id") UUID id, @Valid WizardSpellRequests.Learn input) {
        wizardSpells.learn(wizards.find(id), spells.find(input.spell()), input.level(), input.favourite(), input.acquiredOn());
        return spellsOf(id);
    }

    @DELETE
    @Path("{id}/spells/{spell}")
    public void forget(@PathParam("id") UUID id, @PathParam("spell") UUID spell) {
        wizardSpells.forget(wizards.find(id), spells.find(spell));
    }

    /** Maps a page of wizards, with the relations asked for: one query per relation for the whole page. */
    private java.util.function.Function<Wizard, WizardDTO> withRelations(List<Wizard> page, String include) {
        if (!Rows.include(include, Set.of("spells")).contains("spells")) return w -> WizardDTO.of(w, null);
        Map<UUID, List<WizardSpell>> spells = relations.of(HogwartsRelations.WIZARD_SPELLS,
                page.stream().map(Wizard::getId).toList(), spellOrder(null));
        return w -> WizardDTO.of(w, spells.getOrDefault(w.getId(), List.of()).stream().map(WizardSpellDTO::of).toList());
    }

    private List<WizardSpellDTO> spellsOf(UUID id) {
        return relations.list(HogwartsRelations.WIZARD_SPELLS, id, spellOrder(null)).stream().map(WizardSpellDTO::of).toList();
    }

    /** The order of a wizard's spells: the query string's, then favourites first, the best known, by name. */
    private static List<Paging.Sort> spellOrder(String sort) {
        return Paging.order(sort, SPELLS_SORTABLE, Paging.Sort.desc(WizardSpellBase_.favourite),
                Paging.Sort.desc(WizardSpellBase_.level), Paging.Sort.asc(WizardSpellBase_.spell, SpellBase_.name));
    }

    private void apply(WizardRequests.Fields input, Wizard w) {
        if (input.professor() != (w instanceof Professor)) throw new BadRequestException("The type of a wizard does not change");
        w.setName(input.name());
        w.setYearOfBirth(input.yearOfBirth());
        w.setEnrolledOn(input.enrolledOn());
        w.setPatronus(input.patronus());
        w.setWand(input.wand());
        w.setTrunk(input.trunk());
        if (input.schoolStatus() != null) w.setSchoolStatus(input.schoolStatus());
        else if (w.getSchoolStatus() == null) w.setSchoolStatus(SchoolStatus.ENROLLED);
        w.setHouse(input.house() == null ? null : house(input.house()));
        if (w instanceof Professor p) p.setSubject(input.subject());
    }

    private House house(UUID id) {
        return houses.byId(id).orElseThrow(() -> new RuleViolation("unknownHouse", "No house " + id));
    }
}
