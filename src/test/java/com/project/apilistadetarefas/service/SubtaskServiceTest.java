package com.project.apilistadetarefas.service;

import com.project.apilistadetarefas.dto.request.SubtaskRequest;
import com.project.apilistadetarefas.dto.request.SubtaskReorderRequest;
import com.project.apilistadetarefas.entity.Subtask;
import com.project.apilistadetarefas.entity.Task;
import com.project.apilistadetarefas.entity.User;
import com.project.apilistadetarefas.exception.enums.ErrorCode;
import com.project.apilistadetarefas.exception.exceptions.BusinessException;
import com.project.apilistadetarefas.mapper.SubtaskMapper;
import com.project.apilistadetarefas.repository.SubtaskRepository;
import com.project.apilistadetarefas.repository.TaskRepository;
import com.project.apilistadetarefas.security.utils.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SubtaskServiceTest {

    private SubtaskRepository subtaskRepository;
    private TaskRepository taskRepository;
    private CurrentUser currentUser;
    private SubtaskService subtaskService;
    private User user;
    private Task task;

    @BeforeEach
    void setUp() {
        subtaskRepository = mock(SubtaskRepository.class);
        taskRepository = mock(TaskRepository.class);
        currentUser = mock(CurrentUser.class);
        user = User.builder().id(1L).build();
        task = Task.builder().id(2L).user(user).build();
        subtaskService = new SubtaskService(
                subtaskRepository,
                taskRepository,
                mock(SubtaskMapper.class),
                currentUser
        );

        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.findByIdAndUser(2L, user)).thenReturn(Optional.of(task));
    }

    @Test
    void insertAssignsNextPositionAndReopensCompletedParent() {
        task.setCompleted(true);
        task.setCompletedAt(LocalDateTime.now());
        when(subtaskRepository.maxPositionByTask(task)).thenReturn(2);
        when(subtaskRepository.save(any(Subtask.class))).thenAnswer(invocation -> invocation.getArgument(0));

        subtaskService.insert(2L, new SubtaskRequest("  Review  ", "  details  "));

        assertFalse(task.isCompleted());
        assertNull(task.getCompletedAt());
        verify(subtaskRepository).save(argThat(subtask ->
                subtask.getTask() == task
                        && subtask.getTitle().equals("Review")
                        && subtask.getDescription().equals("details")
                        && !subtask.isCompleted()
                        && subtask.getPosition() == 3
        ));
    }

    @Test
    void findByIdRejectsSubtaskOutsideRequestedParent() {
        when(subtaskRepository.findByIdAndTask(9L, task)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> subtaskService.findById(2L, 9L));

        assertEquals(ErrorCode.SUBTASK_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    void reorderRejectsDuplicateSubtaskIds() {
        var request = new SubtaskReorderRequest(List.of(
                new SubtaskReorderRequest.SubtaskOrderItem(1L, 0),
                new SubtaskReorderRequest.SubtaskOrderItem(1L, 1)
        ));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> subtaskService.reorder(2L, request));

        assertEquals(ErrorCode.SUBTASK_INVALID_ORDER.getCode(), exception.getCode());
        verify(subtaskRepository, never()).findAllByIdInAndTask(any(), any());
    }
}