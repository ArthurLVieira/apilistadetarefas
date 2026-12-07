package com.project.apilistadetarefas.controller;

import com.project.apilistadetarefas.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TaskControllerTest {

    private TaskService taskService;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        taskService = mock(TaskService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(new TaskController(taskService))
                .setValidator(validator)
                .build();
    }

    @Test
    void setCompleteReadsCompletionFromJsonBody() throws Exception {
        when(taskService.setCompletion(1L, true)).thenReturn(null);

        mockMvc.perform(patch("/api/tasks/1/completion")
                        .contentType(APPLICATION_JSON)
                        .content("{\"completed\":true}"))
                .andExpect(status().isOk());

        verify(taskService).setCompletion(1L, true);
    }

    @Test
    void setCompleteRejectsBodyWithoutCompletedField() throws Exception {
        mockMvc.perform(patch("/api/tasks/1/completion")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchReceivesCategoryIdsTagIdsTitleAndCompletionAsQueryParameters() throws Exception {
        when(taskService.search(List.of(1L, 2L), List.of(7L, 8L), "planejar", true)).thenReturn(List.of());

        mockMvc.perform(get("/api/tasks")
                        .param("categoryIds", "1", "2")
                        .param("tagIds", "7", "8")
                        .param("title", "planejar")
                        .param("complet", "true"))
                .andExpect(status().isOk());

        verify(taskService).search(List.of(1L, 2L), List.of(7L, 8L), "planejar", true);
    }

    @Test
    void insertRejectsNonPositiveTagIds() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"Task\",\"tagIds\":[0]}"))
                .andExpect(status().isBadRequest());
    }
}