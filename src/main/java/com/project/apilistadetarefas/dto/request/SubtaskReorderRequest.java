package com.project.apilistadetarefas.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record SubtaskReorderRequest(
        @NotEmpty(message = "Informe ao menos uma subtarefa para reordenar")
        List<@NotNull @Valid SubtaskOrderItem> items
) {
    public record SubtaskOrderItem(
            @NotNull @Positive Long id,
            @NotNull @PositiveOrZero Integer position
    ) {}
}