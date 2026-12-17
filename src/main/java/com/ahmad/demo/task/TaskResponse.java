package com.ahmad.demo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** What the API returns for a task. springdoc turns this record into the "TaskResponse" schema. */
@Schema(description = "A task")
public record TaskResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1") Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Write the docs") String title,
        String description,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) TaskStatus status,
        LocalDate dueDate,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) OffsetDateTime createdAt) {

    static TaskResponse from(TaskEntity e) {
        return new TaskResponse(e.getId(), e.getTitle(), e.getDescription(), e.getStatus(),
                e.getDueDate(), e.getCreatedAt());
    }
}
