package com.aixpertsoft.hogwarts.rest;

import com.aixpertsoft.hogwarts.rules.CommittedLog;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.UUID;

/** /api/committed?object=Wizard&amp;id=...: the last changes a listener of EntityCommitted saw, newest first. */
@Path("committed")
@Produces(MediaType.APPLICATION_JSON)
public class CommittedResource {

    @Inject
    CommittedLog log;

    @GET
    public List<CommittedLog.Entry> entries(@QueryParam("object") String object, @QueryParam("id") UUID id) {
        return log.entries(object, id);
    }
}
