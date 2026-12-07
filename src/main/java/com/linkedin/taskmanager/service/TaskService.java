package com.linkedin.taskmanager.service;

import com.linkedin.taskmanager.exception.TaskNotFoundException;
import com.linkedin.taskmanager.model.Task;
import com.linkedin.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found, id: " + id));
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public Task updateTask(long id, Task taskData) {
        Task taskToUpdate = getTaskById(id);
        taskToUpdate.setTitle(taskData.getTitle());
        taskToUpdate.setStatus(taskData.getStatus());
        return taskRepository.save(taskToUpdate);
    }

    public Task updateTaskStatus(long id, String status) {
        Task taskToUpdate = getTaskById(id);
        taskToUpdate.setStatus(status);
        return taskRepository.save(taskToUpdate);
    }

    public void deleteTask(long id) {
        Task taskToDelete = getTaskById(id);
        taskRepository.delete(taskToDelete);
    }
}
