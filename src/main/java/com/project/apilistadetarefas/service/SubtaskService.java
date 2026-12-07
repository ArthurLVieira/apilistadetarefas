package com.project.apilistadetarefas.service;

import com.project.apilistadetarefas.dto.request.SubtaskReorderRequest;
import com.project.apilistadetarefas.dto.request.SubtaskRequest;
import com.project.apilistadetarefas.dto.response.SubtaskResponse;
import com.project.apilistadetarefas.entity.Subtask;
import com.project.apilistadetarefas.entity.Task;
import com.project.apilistadetarefas.exception.enums.ErrorCode;
import com.project.apilistadetarefas.exception.exceptions.BusinessException;
import com.project.apilistadetarefas.mapper.SubtaskMapper;
import com.project.apilistadetarefas.repository.SubtaskRepository;
import com.project.apilistadetarefas.repository.TaskRepository;
import com.project.apilistadetarefas.security.utils.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class SubtaskService {

    private final SubtaskRepository subtaskRepository;
    private final TaskRepository taskRepository;
    private final SubtaskMapper subtaskMapper;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<SubtaskResponse> findAll(Long taskId) {
        Task task = getOwnedTaskOrThrow(taskId);
        return subtaskRepository.findByTaskOrderByPositionAscIdAsc(task).stream()
                .map(subtaskMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubtaskResponse findById(Long taskId, Long subtaskId) {
        Task task = getOwnedTaskOrThrow(taskId);
        return subtaskMapper.toResponse(getSubtaskOrThrow(subtaskId, task));
    }

    public SubtaskResponse insert(Long taskId, SubtaskRequest request) {
        Task task = getOwnedTaskOrThrow(taskId);
        if (task.isCompleted()) {
            task.setCompleted(false);
            task.setCompletedAt(null);
        }

        Subtask subtask = Subtask.builder()
                .task(task)
                .title(request.title().trim())
                .description(trimToNull(request.description()))
                .completed(false)
                .position(subtaskRepository.maxPositionByTask(task) + 1)
                .build();

        return subtaskMapper.toResponse(subtaskRepository.save(subtask));
    }

    public SubtaskResponse update(Long taskId, Long subtaskId, SubtaskRequest request) {
        Task task = getOwnedTaskOrThrow(taskId);
        Subtask subtask = getSubtaskOrThrow(subtaskId, task);
        subtask.setTitle(request.title().trim());
        subtask.setDescription(trimToNull(request.description()));
        return subtaskMapper.toResponse(subtaskRepository.save(subtask));
    }

    public SubtaskResponse setCompletion(Long taskId, Long subtaskId, boolean completed) {
        Task task = getOwnedTaskOrThrow(taskId);
        Subtask subtask = getSubtaskOrThrow(subtaskId, task);
        subtask.setCompleted(completed);

        if (!completed && task.isCompleted()) {
            task.setCompleted(false);
            task.setCompletedAt(null);
        }

        return subtaskMapper.toResponse(subtaskRepository.save(subtask));
    }

    public void reorder(Long taskId, SubtaskReorderRequest request) {
        Task task = getOwnedTaskOrThrow(taskId);
        List<Long> ids = request.items().stream()
                .map(SubtaskReorderRequest.SubtaskOrderItem::id)
                .toList();
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new BusinessException(ErrorCode.SUBTASK_INVALID_ORDER);
        }

        List<Subtask> subtasks = subtaskRepository.findAllByIdInAndTask(ids, task);
        if (subtasks.size() != ids.size()) {
            throw new BusinessException(ErrorCode.SUBTASK_NOT_FOUND);
        }

        Map<Long, Subtask> subtasksById = subtasks.stream()
                .collect(Collectors.toMap(Subtask::getId, Function.identity()));
        request.items().forEach(item -> subtasksById.get(item.id()).setPosition(item.position()));
    }

    public void deleteById(Long taskId, Long subtaskId) {
        Task task = getOwnedTaskOrThrow(taskId);
        subtaskRepository.delete(getSubtaskOrThrow(subtaskId, task));
    }

    private Task getOwnedTaskOrThrow(Long taskId) {
        return taskRepository.findByIdAndUser(taskId, currentUser.getUser())
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
    }

    private Subtask getSubtaskOrThrow(Long subtaskId, Task task) {
        return subtaskRepository.findByIdAndTask(subtaskId, task)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBTASK_NOT_FOUND));
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}