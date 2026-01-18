package org.acme.resource.api;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.tag.TaskTagRequestDTO;
import org.acme.service.TaskTagsService;

@Path("/api/task-tags")
@Produces(MediaType.APPLICATION_JSON)   // все ответы в JSON
@Consumes(MediaType.APPLICATION_JSON)   // принимаем JSON в POST
public class TaskTagsResource {

    @Inject
    TaskTagsService service;

    @GET
    public Uni<Response> listTaskTags() {
        return service.listTaskTags();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getTaskTag(@PathParam("id") Long id) {
        return service.getTaskTag(id);
    }

    @POST
    public Uni<Response> createTaskTag(TaskTagRequestDTO dto) {
        return service.createTaskTag(dto);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteTaskTag(@PathParam("id") Long id) {
        return service.deleteTaskTag(id);
    }
}
