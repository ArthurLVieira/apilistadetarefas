package com.project.apilistadetarefas.service;

import com.project.apilistadetarefas.entity.User;
import com.project.apilistadetarefas.dto.request.TaskRequest;
import com.project.apilistadetarefas.entity.Priority;
import com.project.apilistadetarefas.entity.Tag;
import com.project.apilistadetarefas.entity.Task;
import com.project.apilistadetarefas.exception.enums.ErrorCode;
import com.project.apilistadetarefas.exception.exceptions.BusinessException;
import com.project.apilistadetarefas.mapper.TaskMapper;
import com.project.apilistadetarefas.repository.CategoryRepository;
import com.project.apilistadetarefas.repository.SubtaskRepository;
import com.project.apilistadetarefas.repository.TagRepository;
import com.project.apilistadetarefas.repository.TaskRepository;
import com.project.apilistadetarefas.security.utils.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private TaskRepository taskRepository;
    private SubtaskRepository subtaskRepository;
    private TagRepository tagRepository;
    private PriorityService priorityService;
    private CurrentUser currentUser;
    private TaskService taskService;
    private User user;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        subtaskRepository = mock(SubtaskRepository.class);
        tagRepository = mock(TagRepository.class);
        priorityService = mock(PriorityService.class);
        currentUser = mock(CurrentUser.class);
        user = User.builder().id(1L).build();
        taskService = new TaskService(
                taskRepository,
                subtaskRepository,
                mock(CategoryRepository.class),
                tagRepository,
                priorityService,
                mock(TaskMapper.class),
                currentUser
        );
    }

    @Test
    void searchUsesCategoryIdsTitleCompletionAndCurrentUser() {
        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.searchByUserWithFiltersWithRelations(
                user, List.of(1L, 2L, 3L), true, List.of(-1L), false, "planejar", true))
                .thenReturn(List.of());

        assertEquals(List.of(), taskService.search(List.of(1L, 2L, 3L), null, " planejar ", true));

        verify(taskRepository).searchByUserWithFiltersWithRelations(
                user, List.of(1L, 2L, 3L), true, List.of(-1L), false, "planejar", true);
    }

    @Test
    void searchUsesTagIdsAndCategoryIdsTogether() {
        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.searchByUserWithFiltersWithRelations(
                user, List.of(1L, 2L), true, List.of(7L, 8L), true, "", null))
                .thenReturn(List.of());

        assertEquals(List.of(), taskService.search(List.of(1L, 2L), List.of(7L, 8L), "  ", null));

        verify(taskRepository).searchByUserWithFiltersWithRelations(
                user, List.of(1L, 2L), true, List.of(7L, 8L), true, "", null);
    }

    @Test
    void searchUsesTagIdsWithoutCategoryFilter() {
        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.searchByUserWithFiltersWithRelations(
                user, List.of(-1L), false, List.of(7L, 8L), true, "", null))
                .thenReturn(List.of());

        assertEquals(List.of(), taskService.search(null, List.of(7L, 8L), null, null));

        verify(taskRepository).searchByUserWithFiltersWithRelations(
                user, List.of(-1L), false, List.of(7L, 8L), true, "", null);
    }

    @Test
    void searchWithoutCategoryOrTagIdsPassesEmptyTitleAndDisablesThoseFilters() {
        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.searchByUserWithFiltersWithRelations(
                user, List.of(-1L), false, List.of(-1L), false, "", null))
                .thenReturn(List.of());

        assertEquals(List.of(), taskService.search(List.of(), List.of(), "  ", null));
        assertEquals(List.of(), taskService.search(null, null, null, null));

        verify(taskRepository, times(2)).searchByUserWithFiltersWithRelations(
                user, List.of(-1L), false, List.of(-1L), false, "", null);
    }

    @Test
    void insertAssociatesTagsOwnedByCurrentUser() {
        Tag tag = Tag.builder().id(7L).name("Important").user(user).build();
        when(currentUser.getUser()).thenReturn(user);
        when(priorityService.resolveDefault()).thenReturn(new Priority());
        when(taskRepository.maxPositionByUser(user)).thenReturn(0);
        when(tagRepository.findByIdInAndUserOrderByNameAsc(List.of(7L), user)).thenReturn(List.of(tag));

        taskService.insert(new TaskRequest("Task", null, null, null, null, List.of(7L)));

        verify(taskRepository).save(argThat(task -> task.getTags().contains(tag)));
    }

    @Test
    void insertRejectsTagNotOwnedByCurrentUser() {
        when(currentUser.getUser()).thenReturn(user);
        when(priorityService.resolveDefault()).thenReturn(new Priority());
        when(tagRepository.findByIdInAndUserOrderByNameAsc(List.of(7L), user)).thenReturn(List.of());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> taskService.insert(new TaskRequest("Task", null, null, null, null, List.of(7L))));

        assertEquals(ErrorCode.TAG_NOT_FOUND.getCode(), exception.getCode());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void setCompletionRejectsTaskWithIncompleteSubtasks() {
        Task task = Task.builder().id(1L).user(user).build();
        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.findByIdAndUser(1L, user)).thenReturn(java.util.Optional.of(task));
        when(subtaskRepository.existsByTaskAndCompletedFalse(task)).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> taskService.setCompletion(1L, true));

        assertEquals(ErrorCode.TASK_HAS_INCOMPLETE_SUBTASKS.getCode(), exception.getCode());
        verify(taskRepository, never()).save(any(Task.class));
    }
}