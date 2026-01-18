package org.acme.resource.api;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.acme.dto.comment.CommentRequestDTO;
import org.acme.service.CommentService;

@Path("/api/comments")
public class CommentsResource {

    @Inject
    CommentService service;

    @GET
    public Uni<Response> listComments() {
        return service.listComments();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getComment(@PathParam("id") Long id) {
        return service.getComment(id);
    }

    @POST
    public Uni<Response> createComment(CommentRequestDTO dto) {
        return service.createComment(dto);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteComment(@PathParam("id") Long id) {
        return service.deleteComment(id);
    }
}
