package com.ahmad.demo.task;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic. Knows nothing about HTTP or the generated API classes. */
@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository repository;

    @Transactional(readOnly = true)
    public List<TaskEntity> list(TaskStatus status) {
        return status == null
                ? repository.findAllByOrderByIdAsc()
                : repository.findByStatusOrderByIdAsc(status);
    }

    @Transactional(readOnly = true)
    public TaskEntity get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public TaskEntity create(String title, String description, TaskStatus status, LocalDate dueDate) {
        TaskEntity task = new TaskEntity();
        apply(task, title, description, status, dueDate);
        return repository.save(task);
    }

    public TaskEntity update(Long id, String title, String description, TaskStatus status, LocalDate dueDate) {
        TaskEntity task = get(id);
        apply(task, title, description, status, dueDate);
        return repository.save(task);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private static void apply(TaskEntity task, String title, String description, TaskStatus status, LocalDate dueDate) {
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status == null ? TaskStatus.TODO : status);
        task.setDueDate(dueDate);
    }
}
