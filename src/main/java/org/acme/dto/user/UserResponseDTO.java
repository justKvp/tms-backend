package org.acme.dto.user;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

/** Для ответа клиенту */
public record UserResponseDTO(
        Long id,
        String username,
        String email,
        String fullName,
        String role,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant createdAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant updatedAt
) {}