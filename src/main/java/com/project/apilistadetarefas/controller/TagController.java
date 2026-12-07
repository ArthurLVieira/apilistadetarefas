package com.project.apilistadetarefas.controller;

import com.project.apilistadetarefas.controller.generics.Generic;
import com.project.apilistadetarefas.dto.request.TagRequest;
import com.project.apilistadetarefas.dto.response.TagResponse;
import com.project.apilistadetarefas.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@Tag(name = "Tags", description = "Gerenciamento das tags do usuário autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class TagController implements Generic {

    private final TagService service;

    @GetMapping
    @Operation(summary = "Listar tags")
    public ResponseEntity<List<TagResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("{id}")
    @Operation(summary = "Buscar tag por ID")
    public ResponseEntity<TagResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar tag")
    public ResponseEntity<TagResponse> insert(@Valid @RequestBody TagRequest request) {
        TagResponse response = service.insert(request);
        return ResponseEntity.created(getUri(response.getId())).body(response);
    }

    @PutMapping("{id}")
    @Operation(summary = "Atualizar tag")
    public ResponseEntity<TagResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TagRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Excluir tag")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}