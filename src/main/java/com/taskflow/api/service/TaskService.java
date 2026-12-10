package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final int maxTasks;

    public TaskService(TaskRepository taskRepository,
                       @Value("${taskflow.max-tasks:100}") int maxTasks) {
        this.taskRepository = taskRepository;
        this.maxTasks = maxTasks;
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Task> filterTasks(Boolean completed, String searchTitle) {
        if (completed != null) {
            return taskRepository.findByCompleted(completed);
        }
        if (searchTitle != null && !searchTitle.isBlank()) {
            return taskRepository.findByTitleContainingIgnoreCase(searchTitle.trim());
        }
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Task createTask(String title, String description) {
        if (taskRepository.count() >= maxTasks) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lista de tareas llena");
        }
        return taskRepository.save(new Task(title, description));
    }

    @Transactional
    public Optional<Task> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            return taskRepository.save(task);
        });
    }
}
