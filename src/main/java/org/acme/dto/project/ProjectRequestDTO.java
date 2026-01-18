package org.acme.dto.project;

public record ProjectRequestDTO(
        String name,
        String description,
        String status
) {}