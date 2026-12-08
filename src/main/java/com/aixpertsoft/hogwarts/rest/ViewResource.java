package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.dao.HouseDao;
import com.aixpertsoft.hogwarts.dao.SpellDao;
import com.aixpertsoft.hogwarts.dao.WizardDao;
import com.aixpertsoft.hogwarts.dao.views.dto.HouseRosterViewRow;
import com.aixpertsoft.hogwarts.dao.views.dto.SpellBookViewRow;
import com.aixpertsoft.hogwarts.dao.views.dto.WizardOverviewViewRow;
import com.aixpertsoft.jakartadata.core.Paging;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.function.Function;

/** /api/views/...: the views, flat rows from compile-checked JPQL, run by the DAO of their first entity; name is a "like" pattern (default %). */
@Path("views")
@Produces(MediaType.APPLICATION_JSON)
public class ViewResource {

    @Inject
    WizardDao wizards;

    @Inject
    SpellDao spells;

    @Inject
    HouseDao houses;

    @GET
    @Path("wizard-overview")
    public Paging.PageDTO<WizardOverviewViewRow> wizardOverview(@QueryParam("name") String name, @QueryParam("page") Long page,
                                                                @QueryParam("size") Integer size) {
        return Paging.dto(wizards.wizardOverview(like(name), Paging.request(page, size)), Function.identity());
    }

    @GET
    @Path("spell-book")
    public Paging.PageDTO<SpellBookViewRow> spellBook(@QueryParam("name") String name, @QueryParam("page") Long page,
                                                      @QueryParam("size") Integer size) {
        return Paging.dto(spells.spellBook(like(name), Paging.request(page, size)), Function.identity());
    }

    @GET
    @Path("house-roster")
    public List<HouseRosterViewRow> houseRoster() {
        return houses.houseRoster();
    }

    private static String like(String name) {
        return name == null || name.isBlank() ? "%" : name;
    }
}
