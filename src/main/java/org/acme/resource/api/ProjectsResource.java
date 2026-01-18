package org.acme.resource.api;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.project.ProjectRequestDTO;
import org.acme.service.ProjectService;

@Path("/api/projects")
@Produces(MediaType.APPLICATION_JSON) // все ответы в JSON
@Consumes(MediaType.APPLICATION_JSON) // все входные данные JSON
public class ProjectsResource {

    @Inject
    ProjectService service;

    @GET
    public Uni<Response> listProjects() {
        return service.listProjects();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getProject(@PathParam("id") Long id) {
        return service.getProject(id);
    }

    @POST
    public Uni<Response> createProject(ProjectRequestDTO dto) {
        return service.createProject(dto);
    }

    @PUT
    @Path("/{id}")
    public Uni<Response> updateProject(@PathParam("id") Long id, ProjectRequestDTO dto) {
        return service.updateProject(id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteProject(@PathParam("id") Long id) {
        return service.deleteProject(id);
    }
}
