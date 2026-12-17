package com.ahmad.demo.task;

import com.ahmad.demo.api.model.Task;

/** Converts between the domain and the classes generated from the contract. */
final class TaskMapper {

    private TaskMapper() {
    }

    static Task toApi(TaskEntity entity) {
        return new Task(entity.getId(), entity.getTitle(), toApi(entity.getStatus()), entity.getCreatedAt())
                .description(entity.getDescription())
                .dueDate(entity.getDueDate());
    }

    static com.ahmad.demo.api.model.TaskStatus toApi(TaskStatus status) {
        return com.ahmad.demo.api.model.TaskStatus.valueOf(status.name());
    }

    static TaskStatus toDomain(com.ahmad.demo.api.model.TaskStatus status) {
        return status == null ? null : TaskStatus.valueOf(status.name());
    }
}
