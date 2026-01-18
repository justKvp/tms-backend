package org.acme.resource.api;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.acme.dto.user.UserRequestDTO;
import org.acme.service.UsersService;

@Path("/api/users")
public class UsersResource {

    @Inject
    UsersService service;

    @GET
    public Uni<Response> listUsers() {
        return service.listUsers();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getUser(@PathParam("id") Long id) {
        return service.getUser(id);
    }

    @POST
    public Uni<Response> createUser(UserRequestDTO dto) {
        return service.createUser(dto);
    }

    @PUT
    @Path("/{id}")
    public Uni<Response> updateUser(@PathParam("id") Long id, UserRequestDTO dto) {
        return service.updateUser(id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteUser(@PathParam("id") Long id) {
        return service.deleteUser(id);
    }
}
