package org.acme.dto.task;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public record TaskRequestDTO(
        String title,
        String description,
        String status,
        String priority,
        Long assigneeId,
        Long projectId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant dueDate
) {}