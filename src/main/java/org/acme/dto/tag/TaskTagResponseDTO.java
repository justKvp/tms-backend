package org.acme.dto.tag;

public record TaskTagResponseDTO(
        Long id,
        Long taskId,
        Long tagId
) {}