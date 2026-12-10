package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final List<Task> tasks = new CopyOnWriteArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);
    private final int maxTasks;

    public TaskService(@Value("${taskflow.max-tasks:50}") int maxTasks) {
        this.maxTasks = maxTasks;
        createTask("Configurar Spring Boot", "Inicializar Estructura de TaskFlow API");
        createTask("Estudiar IoC y Beans", "Comprender Inyección de Dependencias");
    }

    public List<Task> getAllTasks() {
        return List.copyOf(tasks);
    }

    public Optional<Task> getTaskById(Long id) {
        return tasks.stream().filter(task -> task.getId().equals(id)).findFirst();
    }

    public Task createTask(String title, String description) {
        if (tasks.size() >= maxTasks) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lista de tareas llena");
        }
        Task task = new Task(title, description);
        task.setId(nextId.getAndIncrement());
        task.setCreatedAt(LocalDateTime.now());
        tasks.add(task);
        return task;
    }

    public Optional<Task> markAsCompleted(Long id) {
        Optional<Task> found = getTaskById(id);
        found.ifPresent(task -> task.setCompleted(true));
        return found;
    }
}
