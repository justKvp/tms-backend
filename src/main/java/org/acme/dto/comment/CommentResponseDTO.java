package org.acme.dto.comment;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public record CommentResponseDTO(
        Long id,
        Long taskId,
        Long authorId,
        String content,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant createdAt
) {}