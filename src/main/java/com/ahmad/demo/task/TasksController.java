package com.ahmad.demo.task;

import com.ahmad.demo.api.TasksApi;
import com.ahmad.demo.api.model.Task;
import com.ahmad.demo.api.model.TaskRequest;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implements the interface generated from tasks-api.yaml.
 * Paths, HTTP methods, parameters and validation all come from the generated
 * TasksApi interface, so this class cannot drift away from the contract.
 */
@RestController
@RequiredArgsConstructor
public class TasksController implements TasksApi {

    private final TaskService service;

    @Override
    public ResponseEntity<List<Task>> listTasks(com.ahmad.demo.api.model.TaskStatus status) {
        List<Task> tasks = service.list(TaskMapper.toDomain(status)).stream()
                .map(TaskMapper::toApi)
                .toList();
        return ResponseEntity.ok(tasks);
    }

    @Override
    public ResponseEntity<Task> createTask(TaskRequest request) {
        TaskEntity created = service.create(request.getTitle(), request.getDescription(),
                TaskMapper.toDomain(request.getStatus()), request.getDueDate());
        return ResponseEntity.created(URI.create("/api/tasks/" + created.getId()))
                .body(TaskMapper.toApi(created));
    }

    @Override
    public ResponseEntity<Task> getTask(Long id) {
        return ResponseEntity.ok(TaskMapper.toApi(service.get(id)));
    }

    @Override
    public ResponseEntity<Task> updateTask(Long id, TaskRequest request) {
        TaskEntity updated = service.update(id, request.getTitle(), request.getDescription(),
                TaskMapper.toDomain(request.getStatus()), request.getDueDate());
        return ResponseEntity.ok(TaskMapper.toApi(updated));
    }

    @Override
    public ResponseEntity<Void> deleteTask(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
