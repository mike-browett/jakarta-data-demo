package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.dao.HouseDao;
import com.aixpertsoft.hogwarts.dao.WizardDao;
import com.aixpertsoft.hogwarts.dao.views.dto.MemberRelationViewRow;
import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.base.HouseBase_;
import com.aixpertsoft.hogwarts.rest.dto.HouseDTO;
import com.aixpertsoft.hogwarts.rest.dto.HouseRequests;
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

/**
 * /api/houses: CRUD, a page sorted from the query string, and the members of a whole page in one more query
 * (?include=members). One transaction per request: one persistence context, lazy loading while the JSON is built.
 */
@Path("houses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Transactional
public class HouseResource {

    private static final Set<String> SORTABLE = Set.of("name", "founder", "animal");

    @Inject
    HouseDao houses;

    @Inject
    WizardDao wizards;

    @GET
    public Paging.PageDTO<HouseDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        // the static metamodel (HouseBase_.name): a type-safe sort, here the default one
        Paging.Result<House> result = houses.page(Paging.request(page, size),
                Paging.order(sort, SORTABLE, Paging.Sort.asc(HouseBase_.name)));
        Map<UUID, List<MemberRelationViewRow>> members = Rows.include(include, Set.of("members")).contains("members")
                ? Rows.byParent(wizards.membersOf(result.items().stream().map(House::getId).toList()), MemberRelationViewRow::houseId)
                : null;
        return Paging.dto(result, h -> HouseDTO.of(h, members == null ? null : members.getOrDefault(h.getId(), List.of())));
    }

    @GET
    @Path("{id}")
    public HouseDTO get(@PathParam("id") UUID id) {
        return HouseDTO.of(houses.find(id), wizards.membersOf(List.of(id)));
    }

    @GET
    @Path("{id}/members")
    public List<MemberRelationViewRow> members(@PathParam("id") UUID id) {
        houses.find(id);
        return wizards.membersOf(List.of(id));
    }

    @POST
    public Response create(@Valid HouseRequests.Create input, @Context UriInfo uri) {
        House house = new House();
        input.applyTo(house);
        house = houses.insert(house);
        return Response.created(uri.getAbsolutePathBuilder().path(house.getId().toString()).build())
                .entity(HouseDTO.of(house, null)).build();
    }

    @PUT
    @Path("{id}")
    public HouseDTO update(@PathParam("id") UUID id, @Valid HouseRequests.Update input) {
        return HouseDTO.of(houses.update(id, input.changeCount(), input::applyTo), null);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") UUID id) {
        houses.delete(id);
    }
}
