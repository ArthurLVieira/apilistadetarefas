package com.project.apilistadetarefas.service;

import com.project.apilistadetarefas.entity.User;
import com.project.apilistadetarefas.mapper.TaskMapper;
import com.project.apilistadetarefas.repository.CategoryRepository;
import com.project.apilistadetarefas.repository.TaskRepository;
import com.project.apilistadetarefas.security.utils.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private TaskRepository taskRepository;
    private CurrentUser currentUser;
    private TaskService taskService;
    private User user;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        currentUser = mock(CurrentUser.class);
        user = User.builder().id(1L).build();
        taskService = new TaskService(
                taskRepository,
                mock(CategoryRepository.class),
                mock(PriorityService.class),
                mock(TaskMapper.class),
                currentUser
        );
    }

    @Test
    void searchUsesCategoryIdsTitleCompletionAndCurrentUser() {
        when(currentUser.getUser()).thenReturn(user);
        when(taskRepository.searchByUserAndCategoryIdInWithRelations(
                user, List.of(1L, 2L, 3L), "planejar", true))
                .thenReturn(List.of());

        assertEquals(List.of(), taskService.search(List.of(1L, 2L, 3L), " planejar ", true));

        verify(taskRepository).searchByUserAndCategoryIdInWithRelations(
                user, List.of(1L, 2L, 3L), "planejar", true);
    }

    @Test
    void searchWithoutCategoriesOrTitlePassesEmptyTitleToUnfilteredTaskQuery() {
        when(currentUser.getUser()).thenReturn(user);

        assertEquals(List.of(), taskService.search(List.of(), "  ", null));
        assertEquals(List.of(), taskService.search(null, null, null));

        verify(taskRepository, times(2)).searchByUserWithRelations(user, "", null);
    }
}