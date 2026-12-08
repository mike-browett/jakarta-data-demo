package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.Owl;
import com.aixpertsoft.hogwarts.entity._OwlBase;
import com.aixpertsoft.hogwarts.repository.OwlRepository;
import com.aixpertsoft.hogwarts.repository.WizardRepository;
import com.aixpertsoft.hogwarts.service.OwlService;
import com.aixpertsoft.hogwarts.service.RuleViolation;
import com.aixpertsoft.hogwarts.view.OwlRow;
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

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** /api/owls: CRUD, the owls of many wizards in one query (/owned-by?owner=..&owner=..), a counter (/delivered). */
@Path("owls")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OwlResource {

    private static final Set<String> SORTABLE = Set.of("name", "breed", "deliveries", "adoptedOn");

    @Inject
    OwlRepository owls;

    @Inject
    WizardRepository wizards;

    @Inject
    OwlService service;

    @GET
    public Paging.PageDto<OwlDto> list(@QueryParam("page") Long page, @QueryParam("size") Integer size, @QueryParam("sort") String sort) {
        return Paging.dto(owls.paged(Paging.request(page, size), Paging.order(sort, SORTABLE, _OwlBase.name.asc())), OwlDto::of);
    }

    /** The owls of the wizards given, e.g. of the wizards on a page: one query (where owner.id in ...). */
    @GET
    @Path("owned-by")
    public List<OwlRow> ownedBy(@QueryParam("owner") List<UUID> owners) {
        if (owners == null || owners.isEmpty()) throw new BadRequestException("Give the owners: ?owner=<id>&owner=<id>");
        return owls.ownedBy(owners);
    }

    @GET
    @Path("{id}")
    public OwlDto get(@PathParam("id") UUID id) {
        return OwlDto.of(service.find(id));
    }

    @POST
    public Response create(@Valid OwlInput input, @Context UriInfo uri) {
        Owl owl = new Owl();
        apply(input, owl);
        owl = service.create(owl);
        return Response.created(uri.getAbsolutePathBuilder().path(owl.getId().toString()).build()).entity(OwlDto.of(owl)).build();
    }

    @PUT
    @Path("{id}")
    public OwlDto update(@PathParam("id") UUID id, @Valid OwlInput input) {
        return OwlDto.of(service.update(id, Rows.changeCount(input.changeCount()), o -> apply(input, o)));
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        service.delete(id);
    }

    /** An owl delivered a letter: an update in the database (deliveries = deliveries + 1). */
    @POST
    @Path("{id}/delivered")
    public OwlDto delivered(@PathParam("id") UUID id) {
        service.delivered(id);
        return OwlDto.of(service.find(id));
    }

    private void apply(OwlInput input, Owl o) {
        o.setName(input.name());
        o.setBreed(input.breed());
        o.setPlumage(input.plumage());
        o.setDeliveries(input.deliveries() == null ? 0 : input.deliveries());
        o.setRingNumber(input.ringNumber());
        if (input.adoptedOn() != null) o.setAdoptedOn(input.adoptedOn());
        if (input.lastSeen() != null) o.setLastSeen(input.lastSeen());
        o.setOwner(input.owner() == null ? null
                : wizards.byId(input.owner()).orElseThrow(() -> new RuleViolation("unknownWizard", "No wizard " + input.owner())));
    }
}
