package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.dao.HouseDao;
import com.aixpertsoft.hogwarts.dao.base.HogwartsRelations;
import com.aixpertsoft.hogwarts.entity.House;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.hogwarts.entity.base.HouseBase_;
import com.aixpertsoft.hogwarts.entity.base.WizardBase_;
import com.aixpertsoft.hogwarts.rest.dto.HouseDTO;
import com.aixpertsoft.hogwarts.rest.dto.HouseRequests;
import com.aixpertsoft.hogwarts.rest.dto.WizardDTO;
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
 * /api/houses: CRUD, a page sorted from the query string, and the members of a whole page in one more query
 * (?include=members); /houses/{id}/members pages the members of one house. One transaction per request: one
 * persistence context, lazy loading while the JSON is built.
 */
@Path("houses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Transactional
public class HouseResource {

    private static final Set<String> SORTABLE = Set.of("name", "founder", "animal");
    private static final Set<String> MEMBERS_SORTABLE = Set.of("name", "yearOfBirth", "enrolledOn", "schoolStatus", "type");

    @Inject
    HouseDao houses;

    @Inject
    RelationDao relations;

    @GET
    public Paging.PageDTO<HouseDTO> list(@QueryParam("page") Long page, @QueryParam("size") Integer size,
                                         @QueryParam("sort") String sort, @QueryParam("include") String include) {
        // the static metamodel (HouseBase_.name): a type-safe sort, here the default one
        Paging.Result<House> result = houses.page(Paging.request(page, size),
                Paging.order(sort, SORTABLE, Paging.Sort.asc(HouseBase_.name)));
        Map<UUID, List<Wizard>> members = Rows.include(include, Set.of("members")).contains("members")
                ? relations.of(HogwartsRelations.HOUSE_MEMBERS, result.items().stream().map(House::getId).toList(), memberOrder(null))
                : null;
        return Paging.dto(result, h -> HouseDTO.of(h, members == null ? null
                : members.getOrDefault(h.getId(), List.of()).stream().map(w -> WizardDTO.of(w, null)).toList()));
    }

    @GET
    @Path("{id}")
    public HouseDTO get(@PathParam("id") UUID id) {
        return HouseDTO.of(houses.find(id), relations.list(HogwartsRelations.HOUSE_MEMBERS, id, memberOrder(null)).stream()
                .map(w -> WizardDTO.of(w, null)).toList());
    }

    @GET
    @Path("{id}/members")
    public Paging.PageDTO<WizardDTO> members(@PathParam("id") UUID id, @QueryParam("page") Long page,
                                              @QueryParam("size") Integer size, @QueryParam("sort") String sort) {
        houses.find(id);
        return Paging.dto(relations.page(HogwartsRelations.HOUSE_MEMBERS, id, Paging.request(page, size), memberOrder(sort)),
                w -> WizardDTO.of(w, null));
    }

    /** The order of a house's members: the query string's, then by name. */
    private static List<Paging.Sort> memberOrder(String sort) {
        return Paging.order(sort, MEMBERS_SORTABLE, Paging.Sort.asc(WizardBase_.name));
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
