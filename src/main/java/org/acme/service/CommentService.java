package org.acme.service;

import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.acme.dto.comment.CommentRequestDTO;
import org.acme.dto.comment.CommentResponseDTO;
import org.acme.entity.Comment;
import org.acme.util.RUtil;

import java.time.Instant;
import java.util.stream.Collectors;

@ApplicationScoped
public class CommentService {

    // ===================== COMMENTS =====================
    @WithSession
    public Uni<Response> listComments() {
        return Comment.<Comment>listAll()
                .onItem().transform(list ->
                        RUtil.ok(list.stream().map(this::toCommentResponse).collect(Collectors.toList()))
                );
    }

    @WithSession
    public Uni<Response> getComment(Long id) {
        return Comment.<Comment>findById(id)
                .onItem().transform(c -> c != null
                        ? RUtil.ok(toCommentResponse(c))
                        : RUtil.notFound(id)
                );
    }

    @WithTransaction
    public Uni<Response> createComment(CommentRequestDTO dto) {
        Comment c = new Comment();
        c.setTaskId(dto.taskId());
        c.setAuthorId(dto.authorId());
        c.setContent(dto.content());
        c.setCreatedAt(Instant.now());
        return c.persist()
                .onItem().transform(v -> RUtil.created(toCommentResponse(c)));
    }

    @WithTransaction
    public Uni<Response> deleteComment(Long id) {
        return Comment.deleteById(id)
                .onItem().transform(deleted -> RUtil.noContent());
    }

    private CommentResponseDTO toCommentResponse(Comment c) {
        return new CommentResponseDTO(
                c.getId(),
                c.getTaskId(),
                c.getAuthorId(),
                c.getContent(),
                c.getCreatedAt()
        );
    }
}
