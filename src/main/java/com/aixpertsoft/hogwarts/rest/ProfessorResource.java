package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.dao.WizardDao;
import com.aixpertsoft.hogwarts.rest.dto.WizardDTO;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * /api/professors?subject=Potions: a query of a subclass. The house is not fetched by the query: it is loaded when
 * the JSON reads it (lazy, batched by hibernate.default_batch_fetch_size).
 */
@Path("professors")
@Produces(MediaType.APPLICATION_JSON)
@Transactional
public class ProfessorResource {

    @Inject
    WizardDao wizards;

    @GET
    public List<WizardDTO> bySubject(@QueryParam("subject") String subject) {
        if (subject == null) throw new BadRequestException("Give the subject: ?subject=Potions");
        return wizards.professorsBySubject(subject).stream().map(p -> WizardDTO.of(p, null)).toList();
    }
}
