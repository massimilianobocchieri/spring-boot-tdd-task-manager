package com.linkedin.taskmanager.service;

import com.linkedin.taskmanager.exception.TaskNotFoundException;
import com.linkedin.taskmanager.model.Task;
import com.linkedin.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final long TASK_ID = 1L;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task defaultTask;

    @BeforeEach
    void setUp() {
        defaultTask = new Task(TASK_ID, "Default task", "To do");
    }

    @Test
    void shouldGetAllTasks() {
        // arrange
        List<Task> tasks = List.of(
                defaultTask,
                new Task(2L, "Task 2", "Done")
        );
        when(taskRepository.findAll()).thenReturn(tasks);

        // act
        List<Task> retrievedTasks = taskService.getAllTasks();

        // assert
        assertNotNull(retrievedTasks);
        assertEquals(2, retrievedTasks.size());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void shouldGetTaskById() {
        // arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(defaultTask));

        // act
        Task retrievedTask = taskService.getTaskById(TASK_ID);

        // assert
        assertNotNull(retrievedTask);
        assertEquals(TASK_ID, retrievedTask.getId());
        assertEquals("Default task", retrievedTask.getTitle());
        assertEquals("To do", retrievedTask.getStatus());
        verify(taskRepository, times(1)).findById(TASK_ID);
    }

    @Test
    void shouldThrowExceptionWhenTaskNotFoundOnGet() {
        // arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.empty());

        // act & assert
        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(TASK_ID));
        verify(taskRepository, times(1)).findById(TASK_ID);
    }

    @Test
    void shouldCreateTask() {
        // arrange
        Task newTask = new Task("New task", "To do");
        when(taskRepository.save(any(Task.class))).thenReturn(newTask);

        // act
        Task createdTask = taskService.createTask(newTask);

        // assert
        assertNotNull(createdTask);
        assertEquals("New task", createdTask.getTitle());
        verify(taskRepository, times(1)).save(newTask);
    }

    @Test
    public void shouldUpdateTaskStatus() {
        // arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(defaultTask));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // act
        Task updatedTask = taskService.updateTaskStatus(TASK_ID, "In progress");

        // assert
        assertNotNull(updatedTask);
        assertEquals("In progress", updatedTask.getStatus());
        verify(taskRepository, times(1)).findById(TASK_ID);
        verify(taskRepository, times(1)).save(defaultTask);
    }

    @Test
    void shouldUpdateTask() {
        // arrange
        Task updatedTaskData = new Task("New title", "Done");
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(defaultTask));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // act
        Task updatedTask = taskService.updateTask(TASK_ID, updatedTaskData);

        // assert
        assertNotNull(updatedTask);
        assertEquals("New title", updatedTask.getTitle());
        assertEquals("Done", updatedTask.getStatus());
        verify(taskRepository, times(1)).findById(TASK_ID);
        verify(taskRepository, times(1)).save(defaultTask);
    }

    @Test
    public void shouldDeleteTask() {
        // arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(defaultTask));

        // act
        taskService.deleteTask(TASK_ID);

        // assert
        verify(taskRepository, times(1)).findById(TASK_ID);
        verify(taskRepository, times(1)).delete(defaultTask);
    }

    @Test
    public void shouldThrowExceptionWhenTaskNotFoundOnDelete() {
        // arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.empty());

        // act & assert
        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(TASK_ID));
        verify(taskRepository, times(1)).findById(TASK_ID);
        verify(taskRepository, never()).delete(any());
    }

}
