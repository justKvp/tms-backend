package org.acme.dto.tag;

public record TaskTagRequestDTO(
        Long taskId,
        Long tagId
) {}
