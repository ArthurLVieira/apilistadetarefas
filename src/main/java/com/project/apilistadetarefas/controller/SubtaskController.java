package com.project.apilistadetarefas.controller;

import com.project.apilistadetarefas.controller.generics.Generic;
import com.project.apilistadetarefas.dto.request.SubtaskReorderRequest;
import com.project.apilistadetarefas.dto.request.SubtaskRequest;
import com.project.apilistadetarefas.dto.request.TaskCompletionRequest;
import com.project.apilistadetarefas.dto.response.SubtaskResponse;
import com.project.apilistadetarefas.service.SubtaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/subtasks")
@RequiredArgsConstructor
@Tag(name = "Subtarefas", description = "Criação e gerenciamento das subtarefas de uma tarefa do usuário autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class SubtaskController implements Generic {

    private final SubtaskService subtaskService;

    @GetMapping
    @Operation(summary = "Listar subtarefas da tarefa")
    public ResponseEntity<List<SubtaskResponse>> findAll(@PathVariable Long taskId) {
        return ResponseEntity.ok(subtaskService.findAll(taskId));
    }

    @GetMapping("/{subtaskId}")
    @Operation(summary = "Buscar subtarefa por ID")
    public ResponseEntity<SubtaskResponse> findById(
            @PathVariable Long taskId,
            @PathVariable Long subtaskId
    ) {
        return ResponseEntity.ok(subtaskService.findById(taskId, subtaskId));
    }

    @PostMapping
    @Operation(summary = "Criar subtarefa")
    public ResponseEntity<SubtaskResponse> insert(
            @PathVariable Long taskId,
            @Valid @RequestBody SubtaskRequest request
    ) {
        SubtaskResponse response = subtaskService.insert(taskId, request);
        return ResponseEntity.created(getUri(response.id())).body(response);
    }

    @PutMapping("/{subtaskId}")
    @Operation(summary = "Atualizar subtarefa")
    public ResponseEntity<SubtaskResponse> update(
            @PathVariable Long taskId,
            @PathVariable Long subtaskId,
            @Valid @RequestBody SubtaskRequest request
    ) {
        return ResponseEntity.ok(subtaskService.update(taskId, subtaskId, request));
    }

    @PatchMapping("/{subtaskId}/completion")
    @Operation(summary = "Atualizar status de conclusão da subtarefa")
    public ResponseEntity<SubtaskResponse> setCompletion(
            @PathVariable Long taskId,
            @PathVariable Long subtaskId,
            @Valid @RequestBody TaskCompletionRequest request
    ) {
        return ResponseEntity.ok(subtaskService.setCompletion(taskId, subtaskId, request.completed()));
    }

    @PutMapping("/reorder")
    @Operation(summary = "Reordenar subtarefas")
    public ResponseEntity<Void> reorder(
            @PathVariable Long taskId,
            @Valid @RequestBody SubtaskReorderRequest request
    ) {
        subtaskService.reorder(taskId, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{subtaskId}")
    @Operation(summary = "Excluir subtarefa")
    public ResponseEntity<Void> deleteById(
            @PathVariable Long taskId,
            @PathVariable Long subtaskId
    ) {
        subtaskService.deleteById(taskId, subtaskId);
        return ResponseEntity.noContent().build();
    }
}