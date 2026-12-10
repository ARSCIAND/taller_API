package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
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
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        List<Task> tasks;
        if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        } else if (title != null && !title.isBlank()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(title.trim());
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream().map(TaskResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> getTaskById(Long id) {
        return taskRepository.findById(id).map(TaskResponseDTO::fromEntity);
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        if (taskRepository.count() >= maxTasks) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lista de tareas llena");
        }
        Task task = new Task(requestDTO.title(), requestDTO.description());
        return TaskResponseDTO.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public Optional<TaskResponseDTO> updateTask(Long id, TaskRequestDTO requestDTO) {
        return taskRepository.findById(id).map(task -> {
            task.setTitle(requestDTO.title());
            task.setDescription(requestDTO.description());
            return TaskResponseDTO.fromEntity(taskRepository.save(task));
        });
    }

    @Transactional
    public Optional<TaskResponseDTO> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            return TaskResponseDTO.fromEntity(taskRepository.save(task));
        });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            return false;
        }
        taskRepository.deleteById(id);
        return true;
    }
}
