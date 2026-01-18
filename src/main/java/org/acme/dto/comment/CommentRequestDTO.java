package org.acme.dto.comment;

public record CommentRequestDTO(
        Long taskId,
        Long authorId,
        String content
) {}