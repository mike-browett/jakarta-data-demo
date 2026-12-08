package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.repository.entity.ProfessorRepository;
import com.aixpertsoft.hogwarts.rest.dto.WizardDto;

import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** /api/professors?subject=Potions: a repository of a subclass, a @Find with a static @OrderBy. */
@Path("professors")
@Produces(MediaType.APPLICATION_JSON)
public class ProfessorResource {

    @Inject
    ProfessorRepository professors;

    @GET
    public List<WizardDto> bySubject(@QueryParam("subject") String subject) {
        if (subject == null) throw new BadRequestException("Give the subject: ?subject=Potions");
        return professors.bySubject(subject).stream().map(p -> WizardDto.of(p, null)).toList();
    }
}
