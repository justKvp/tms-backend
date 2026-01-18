package org.acme.resource.api;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.tag.TagRequestDTO;
import org.acme.service.TagsService;

@Path("/api/tags")
@Produces(MediaType.APPLICATION_JSON)   // ответы в JSON
@Consumes(MediaType.APPLICATION_JSON)   // принимаем JSON
public class TagsResource {

    @Inject
    TagsService service;

    @GET
    public Uni<Response> listTags() {
        return service.listTags();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getTag(@PathParam("id") Long id) {
        return service.getTag(id);
    }

    @POST
    public Uni<Response> createTag(TagRequestDTO dto) {
        return service.createTag(dto);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteTag(@PathParam("id") Long id) {
        return service.deleteTag(id);
    }
}
