package com.project.apilistadetarefas.controller;

import com.project.apilistadetarefas.dto.request.TagRequest;
import com.project.apilistadetarefas.dto.response.TagResponse;
import com.project.apilistadetarefas.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TagControllerTest {

    private TagService service;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        service = mock(TagService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(new TagController(service))
                .setValidator(validator)
                .build();
    }

    @Test
    void findAllDelegatesToService() throws Exception {
        when(service.findAll()).thenReturn(List.of(new TagResponse(1L, "Work", "#AABBCC")));

        mockMvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Work"));

        verify(service).findAll();
    }

    @Test
    void insertValidatesRequestAndDelegatesToService() throws Exception {
        when(service.insert(any(TagRequest.class))).thenReturn(new TagResponse(1L, "Work", "#AABBCC"));

        mockMvc.perform(post("/api/tags")
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Work\",\"color\":\"#AABBCC\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).insert(any(TagRequest.class));
    }

    @Test
    void insertRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/tags")
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findByIdDelegatesToService() throws Exception {
        when(service.findById(1L)).thenReturn(new TagResponse(1L, "Work", "#AABBCC"));

        mockMvc.perform(get("/api/tags/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).findById(1L);
    }

    @Test
    void updateDelegatesToService() throws Exception {
        when(service.update(org.mockito.ArgumentMatchers.eq(1L), any(TagRequest.class)))
                .thenReturn(new TagResponse(1L, "Personal", null));

        mockMvc.perform(put("/api/tags/1")
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Personal\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Personal"));

        verify(service).update(org.mockito.ArgumentMatchers.eq(1L), any(TagRequest.class));
    }

    @Test
    void deleteDelegatesToService() throws Exception {
        mockMvc.perform(delete("/api/tags/1"))
                .andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }
}