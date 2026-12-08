package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.base._HouseBase;
import com.aixpertsoft.hogwarts.repository.entity.HouseRepository;
import com.aixpertsoft.hogwarts.repository.entity.WizardRepository;
import com.aixpertsoft.hogwarts.repository.views.dto.MemberRelationViewRow;
import com.aixpertsoft.hogwarts.rest.dto.HouseDTO;
import com.aixpertsoft.hogwarts.rest.dto.HouseRequests;
import com.aixpertsoft.hogwarts.service.HouseService;
import com.aixpertsoft.jakartadata.core.Paging;
import com.aixpertsoft.jakartadata.core.Rows;

import jakarta.data.page.Page;
import jakarta.inject.Inject;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * /api/houses: CRUD, a page sorted from the query string, and the members of a whole page in one more query
 * (?include=members).
 */
@Path("houses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HouseResource {

    private static final Set<String> SORTABLE = Set.of("name", "founder", "animal");

    @Inject
    HouseRepository houses;

    @Inject
    WizardRepository wizards;

    @Inject
    HouseService service;

    @GET
    public Paging.PageDTO<HouseDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        // the static metamodel (_HouseBase.name): a type-safe sort, here the default one
        Page<House> result = houses.paged(Paging.request(page, size), Paging.order(sort, SORTABLE, _HouseBase.name.asc()));
        Map<UUID, List<MemberRelationViewRow>> members = Rows.include(include, Set.of("members")).contains("members")
                ? Rows.byParent(wizards.membersOf(result.content().stream().map(House::getId).toList()), MemberRelationViewRow::houseId)
                : null;
        return Paging.dto(result, h -> HouseDTO.of(h, members == null ? null : members.getOrDefault(h.getId(), List.of())));
    }

    @GET
    @Path("{id}")
    public HouseDTO get(@PathParam("id") UUID id) {
        return HouseDTO.of(service.find(id), wizards.membersOf(List.of(id)));
    }

    @GET
    @Path("{id}/members")
    public List<MemberRelationViewRow> members(@PathParam("id") UUID id) {
        service.find(id);
        return wizards.membersOf(List.of(id));
    }

    @POST
    public Response create(@Valid HouseRequests.Create input, @Context UriInfo uri) {
        House house = new House();
        input.applyTo(house);
        house = service.create(house);
        return Response.created(uri.getAbsolutePathBuilder().path(house.getId().toString()).build())
                .entity(HouseDTO.of(house, null)).build();
    }

    @PUT
    @Path("{id}")
    public HouseDTO update(@PathParam("id") UUID id, @Valid HouseRequests.Update input) {
        return HouseDTO.of(service.update(id, input.changeCount(), input::applyTo), null);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        service.delete(id);
    }
}
