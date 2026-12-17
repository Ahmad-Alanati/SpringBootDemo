package com.ahmad.demo.task;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Code-First: this class IS the API definition.
 * Paths, methods and parameters come from the Spring annotations, and the
 * descriptions come from the OpenAPI annotations. springdoc reads both at
 * runtime and publishes the spec at /v3/api-docs.
 */
@RestController
@RequestMapping(path = "/api/tasks", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Create, read, update and delete tasks")
public class TasksController {

    private final TaskService service;

    @GetMapping
    @Operation(summary = "List tasks", operationId = "listTasks")
    public List<TaskResponse> listTasks(
            @Parameter(description = "Only return tasks with this status")
            @RequestParam(required = false) TaskStatus status) {
        return service.list(status).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one task", operationId = "getTask")
    @ApiResponse(responseCode = "200", description = "The task")
    @ApiResponse(responseCode = "404", description = "No task with this id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TaskResponse getTask(@PathVariable Long id) {
        return TaskResponse.from(service.get(id));
    }

    @PostMapping
    @Operation(summary = "Create a task", operationId = "createTask")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "The request body is invalid",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        TaskEntity created = service.create(request.title(), request.description(),
                request.status(), request.dueDate());
        return ResponseEntity.created(URI.create("/api/tasks/" + created.getId()))
                .body(TaskResponse.from(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a task", operationId = "updateTask")
    @ApiResponse(responseCode = "200", description = "The updated task")
    @ApiResponse(responseCode = "400", description = "The request body is invalid",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "No task with this id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return TaskResponse.from(service.update(id, request.title(), request.description(),
                request.status(), request.dueDate()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task", operationId = "deleteTask")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "No task with this id",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
