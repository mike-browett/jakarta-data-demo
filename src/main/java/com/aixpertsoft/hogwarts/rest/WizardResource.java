package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.Professor;
import com.aixpertsoft.hogwarts.entity.SchoolStatus;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity._WizardBase;
import com.aixpertsoft.hogwarts.repository.HouseRepository;
import com.aixpertsoft.hogwarts.repository.OwlRepository;
import com.aixpertsoft.hogwarts.repository.WizardRepository;
import com.aixpertsoft.hogwarts.repository.WizardSpellRepository;
import com.aixpertsoft.hogwarts.service.RuleViolation;
import com.aixpertsoft.hogwarts.service.WizardService;
import com.aixpertsoft.hogwarts.view.KnownSpellRow;
import com.aixpertsoft.hogwarts.view.OwlRow;
import jakarta.data.Order;
import jakarta.data.page.CursoredPage;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.inject.Inject;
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

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * /api/wizards: wizards and professors. A page of wizards with their owls and spells costs three queries, whatever
 * the page size (?include=owls,spells); /cursor pages by a cursor (the sort key of the last row) instead of a number.
 */
@Path("wizards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WizardResource {

    private static final Set<String> SORTABLE = Set.of("name", "yearOfBirth", "enrolledOn", "schoolStatus", "type");

    @Inject
    WizardRepository wizards;

    @Inject
    HouseRepository houses;

    @Inject
    OwlRepository owls;

    @Inject
    WizardSpellRepository wizardSpells;

    @Inject
    WizardService service;

    @GET
    public Paging.PageDto<WizardDto> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                          @QueryParam("sort") String sort, @QueryParam("include") String include) {
        Page<Wizard> result = wizards.paged(Paging.request(page, size), Paging.order(sort, SORTABLE, _WizardBase.name.asc()));
        return Paging.dto(result, withRelations(result.content(), include));
    }

    /**
     * Cursor pagination: ?after=&lt;next of the previous page&gt;. The order is fixed (name, then the primary key), the
     * cursor is its key on the last row.
     */
    @GET
    @Path("cursor")
    public CursorPageDto<WizardDto> cursor(@QueryParam("size") Integer size, @QueryParam("after") String after,
                                           @QueryParam("include") String include) {
        PageRequest request = Paging.request(1L, size).withoutTotal();
        if (after != null && !after.isBlank()) request = request.afterCursor(decode(after));
        Order<Wizard> order = Order.by(_WizardBase.name.asc(), _WizardBase.objNr.asc());
        CursoredPage<Wizard> result = wizards.cursored(request, order);
        List<Wizard> content = result.content();
        var map = withRelations(content, include);
        String next = result.hasNext() && !content.isEmpty() ? encode(result.cursor(content.size() - 1)) : null;
        return new CursorPageDto<>(content.stream().map(map).toList(), next);
    }

    public record CursorPageDto<T>(List<T> items, String next) {
    }

    @GET
    @Path("{id}")
    public WizardDto get(@PathParam("id") UUID id) {
        return WizardDto.of(service.find(id), owls.ownedBy(List.of(id)), wizardSpells.knownBy(List.of(id)));
    }

    @GET
    @Path("{id}/owls")
    public List<OwlRow> owlsOf(@PathParam("id") UUID id) {
        service.find(id);
        return owls.ownedBy(List.of(id));
    }

    @POST
    public Response create(@Valid WizardInput input, @Context UriInfo uri) {
        Wizard wizard = input.professor() ? new Professor() : new Wizard();
        apply(input, wizard);
        wizard = service.create(wizard);
        return Response.created(uri.getAbsolutePathBuilder().path(wizard.getId().toString()).build())
                .entity(WizardDto.of(wizard, null, null)).build();
    }

    @PUT
    @Path("{id}")
    public WizardDto update(@PathParam("id") UUID id, @Valid WizardInput input) {
        return WizardDto.of(service.update(id, Rows.changeCount(input.changeCount()), w -> apply(input, w)), null, null);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        service.delete(id);
    }

    /** The relation WizardSpell: learn a spell (or change its level), forget it. */
    @POST
    @Path("{id}/spells")
    public List<KnownSpellRow> learn(@PathParam("id") UUID id, @Valid LearnInput input) {
        service.learn(id, input.spell(), input.level(), input.favourite());
        return wizardSpells.knownBy(List.of(id));
    }

    @DELETE
    @Path("{id}/spells/{spell}")
    public void forget(@PathParam("id") UUID id, @PathParam("spell") UUID spell) {
        service.forget(id, spell);
    }

    /** Maps a page of wizards, with the relations asked for: one query per relation for the whole page. */
    private java.util.function.Function<Wizard, WizardDto> withRelations(List<Wizard> page, String include) {
        Set<String> relations = Rows.include(include, Set.of("owls", "spells"));
        List<UUID> ids = page.stream().map(Wizard::getId).toList();
        Map<UUID, List<OwlRow>> owlsOf = relations.contains("owls") ? Rows.byParent(owls.ownedBy(ids), OwlRow::ownerId) : null;
        Map<UUID, List<KnownSpellRow>> spellsOf = relations.contains("spells") ? Rows.byParent(wizardSpells.knownBy(ids), KnownSpellRow::wizardId) : null;
        return w -> WizardDto.of(w,
                owlsOf == null ? null : owlsOf.getOrDefault(w.getId(), List.of()),
                spellsOf == null ? null : spellsOf.getOrDefault(w.getId(), List.of()));
    }

    private void apply(WizardInput input, Wizard w) {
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

    /** The cursor of a row (its name and primary key) as an opaque string. */
    private static String encode(PageRequest.Cursor cursor) {
        String name = Base64.getUrlEncoder().withoutPadding().encodeToString(((String) cursor.get(0)).getBytes(StandardCharsets.UTF_8));
        return name + "." + cursor.get(1);
    }

    private static PageRequest.Cursor decode(String after) {
        int dot = after.lastIndexOf('.');
        try {
            String name = new String(Base64.getUrlDecoder().decode(after.substring(0, dot)), StandardCharsets.UTF_8);
            return PageRequest.Cursor.forKey(name, Long.parseLong(after.substring(dot + 1)));
        } catch (RuntimeException e) {
            throw new BadRequestException("Not a cursor: " + after);
        }
    }
}
