package com.ahmad.demo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Body of POST and PUT /api/tasks. Written by hand (Code-First):
 * the validation annotations here become the "required" and "maxLength" rules in the generated spec.
 */
@Schema(description = "Data to create or replace a task")
public record TaskRequest(
        @Schema(example = "Write the docs") @NotBlank @Size(max = 120) String title,
        @Schema(example = "Explain Code-First with diagrams") @Size(max = 1000) String description,
        @Schema(description = "Defaults to TODO") TaskStatus status,
        @Schema(example = "2026-12-31") LocalDate dueDate) {
}
