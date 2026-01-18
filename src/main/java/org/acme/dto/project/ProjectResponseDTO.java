package org.acme.dto.project;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public record ProjectResponseDTO(
        Long id,
        String name,
        String description,
        String status,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant createdAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant updatedAt
) {}