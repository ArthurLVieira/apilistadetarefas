package com.project.apilistadetarefas.controller;

import com.project.apilistadetarefas.service.SubtaskService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class SubtaskControllerTest {

    private SubtaskService subtaskService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        subtaskService = mock(SubtaskService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(new SubtaskController(subtaskService))
                .setValidator(validator)
                .build();
    }

    @Test
    void findAllUsesTheNestedTaskRoute() throws Exception {
        when(subtaskService.findAll(2L)).thenReturn(List.of());

        mockMvc.perform(get("/api/tasks/2/subtasks"))
                .andExpect(status().isOk());

        verify(subtaskService).findAll(2L);
    }

    @Test
    void insertRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/tasks/2/subtasks")
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }
}