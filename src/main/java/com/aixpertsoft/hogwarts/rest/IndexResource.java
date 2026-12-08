package com.aixpertsoft.hogwarts.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.LinkedHashMap;
import java.util.Map;

/** GET /api: what there is to try. */
@Path("")
@Produces(MediaType.APPLICATION_JSON)
public class IndexResource {

    @GET
    public Map<String, String> index() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("houses", "/api/houses?sort=-name&include=members");
        m.put("wizards", "/api/wizards?page=1&size=20&sort=-yearOfBirth&include=owls,spells");
        m.put("wizardsByCursor", "/api/wizards/cursor?size=20 (then ?after=<next>)");
        m.put("professors", "/api/professors?subject=Potions");
        m.put("spells", "/api/spells?include=casters");
        m.put("spellsByCategory", "/api/spells/category/CHARM?sort=-difficulty");
        m.put("spellByIncantation", "/api/spells/by/incantation/Lumos");
        m.put("owls", "/api/owls");
        m.put("owlsOfManyWizards", "/api/owls/owned-by?owner=<id>&owner=<id>");
        m.put("wizardOverview", "/api/views/wizard-overview?name=%25potter%25");
        m.put("spellBook", "/api/views/spell-book?name=%25us");
        m.put("houseRoster", "/api/views/house-roster");
        return m;
    }
}
