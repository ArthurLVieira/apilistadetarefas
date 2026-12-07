package com.project.apilistadetarefas.dto.response;

import java.time.LocalDateTime;

public record SubtaskResponse(
        Long id,
        Long taskId,
        String title,
        String description,
        boolean completed,
        int position,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}