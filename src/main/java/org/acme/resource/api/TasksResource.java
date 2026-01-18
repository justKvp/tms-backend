package org.acme.resource.api;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.task.TaskRequestDTO;
import org.acme.service.TaskService;

@Path("/api/tasks")
@Produces(MediaType.APPLICATION_JSON)   // ответы в JSON
@Consumes(MediaType.APPLICATION_JSON)   // принимаем JSON
public class TasksResource {

    @Inject
    TaskService service;

    @GET
    public Uni<Response> listTasks() {
        return service.listTasks();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getTask(@PathParam("id") Long id) {
        return service.getTask(id);
    }

    @POST
    public Uni<Response> createTask(TaskRequestDTO dto) {
        return service.createTask(dto);
    }

    @PUT
    @Path("/{id}")
    public Uni<Response> updateTask(@PathParam("id") Long id, TaskRequestDTO dto) {
        return service.updateTask(id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteTask(@PathParam("id") Long id) {
        return service.deleteTask(id);
    }
}
