package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.repository.views.HogwartsViews;
import com.aixpertsoft.hogwarts.repository.views.dto.HouseRoster;
import com.aixpertsoft.hogwarts.repository.views.dto.SpellBookEntry;
import com.aixpertsoft.hogwarts.repository.views.dto.WizardOverview;
import com.aixpertsoft.jakartadata.core.Paging;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.function.Function;

/** /api/views/...: the views, flat rows from @Query methods; name is a "like" pattern (default %). */
@Path("views")
@Produces(MediaType.APPLICATION_JSON)
public class ViewResource {

    @Inject
    HogwartsViews views;

    @GET
    @Path("wizard-overview")
    public Paging.PageDTO<WizardOverview> wizardOverview(@QueryParam("name") String name, @QueryParam("page") Long page,
                                                         @QueryParam("size") Integer size) {
        return Paging.dto(views.wizardOverview(like(name), Paging.request(page, size)), Function.identity());
    }

    @GET
    @Path("spell-book")
    public Paging.PageDTO<SpellBookEntry> spellBook(@QueryParam("name") String name, @QueryParam("page") Long page,
                                                    @QueryParam("size") Integer size) {
        return Paging.dto(views.spellBook(like(name), Paging.request(page, size)), Function.identity());
    }

    @GET
    @Path("house-roster")
    public List<HouseRoster> houseRoster() {
        return views.houseRoster();
    }

    private static String like(String name) {
        return name == null || name.isBlank() ? "%" : name;
    }
}
