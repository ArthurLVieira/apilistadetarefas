package com.project.apilistadetarefas.mapper;

import com.project.apilistadetarefas.dto.response.SubtaskResponse;
import com.project.apilistadetarefas.entity.Subtask;
import org.springframework.stereotype.Component;

@Component
public class SubtaskMapper {

    public SubtaskResponse toResponse(Subtask subtask) {
        return new SubtaskResponse(
                subtask.getId(),
                subtask.getTask().getId(),
                subtask.getTitle(),
                subtask.getDescription(),
                subtask.isCompleted(),
                subtask.getPosition(),
                subtask.getCreatedAt(),
                subtask.getUpdatedAt()
        );
    }
}