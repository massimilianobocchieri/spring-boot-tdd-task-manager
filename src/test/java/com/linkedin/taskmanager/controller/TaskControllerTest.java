package com.linkedin.taskmanager.controller;

import com.linkedin.taskmanager.exception.TaskNotFoundException;
import com.linkedin.taskmanager.model.Task;
import com.linkedin.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final String BASE_URL = "/tasks";
    private static final long TASK_ID = 1L;

    @MockitoBean
    private TaskService taskService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Task defaultTask;

    @BeforeEach
    void setUp() {
        defaultTask = new Task(TASK_ID, "Default task", "To do");
    }

    @Test
    void shouldGetAllTasks() throws Exception {
        // arrange
        List<Task> tasks = List.of(
                defaultTask,
                new Task(2L, "Task 2", "In progress")
        );
        when(taskService.getAllTasks()).thenReturn(tasks);

        // act & assert
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Default task"))
                .andExpect(jsonPath("$[1].title").value("Task 2"));

        verify(taskService, times(1)).getAllTasks();
    }

    @Test
    void shouldGetTaskById() throws Exception {
        // arrange
        when(taskService.getTaskById(TASK_ID)).thenReturn(defaultTask);

        // act & assert
        mockMvc.perform(get(BASE_URL + "/{id}", TASK_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TASK_ID))
                .andExpect(jsonPath("$.title").value("Default task"))
                .andExpect(jsonPath("$.status").value("To do"));

        verify(taskService, times(1)).getTaskById(TASK_ID);
    }

    @Test
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {
        // arrange
        when(taskService.getTaskById(TASK_ID))
                .thenThrow(new TaskNotFoundException("Task not found, id: " + TASK_ID));

        // act & assert
        mockMvc.perform(get(BASE_URL + "/{id}", TASK_ID))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Task not found, id: " + TASK_ID));

        verify(taskService, times(1)).getTaskById(TASK_ID);
    }

    @Test
    void shouldCreateTask() throws Exception {
        // arrange
        Task taskToCreate = new Task("Default task", "To do");
        when(taskService.createTask(any(Task.class))).thenReturn(defaultTask);

        // act & assert
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskToCreate)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/tasks/" + TASK_ID)))
                .andExpect(jsonPath("$.title").value("Default task"))
                .andExpect(jsonPath("$.status").value("To do"));

        verify(taskService, times(1)).createTask(argThat(t ->
                "Default task".equals(t.getTitle()) && "To do".equals(t.getStatus())
        ));
    }

    @Test
    void shouldReturnBadRequestWhenCreateTaskInputIsInvalid() throws Exception {
        // arrange
        Task invalidTask = new Task("", "To do");

        // act & assert
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidTask)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldUpdateTask() throws Exception {
        // arrange
        Task updatedTask = new Task(TASK_ID, "Updated task", "In progress");
        when(taskService.updateTask(eq(TASK_ID), any(Task.class))).thenReturn(updatedTask);

        // act & assert
        mockMvc.perform(put(BASE_URL + "/{id}", TASK_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TASK_ID))
                .andExpect(jsonPath("$.title").value("Updated task"))
                .andExpect(jsonPath("$.status").value("In progress"));

        verify(taskService, times(1)).updateTask(eq(TASK_ID), any(Task.class));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        // arrange
        doNothing().when(taskService).deleteTask(TASK_ID);

        // act & assert
        mockMvc.perform(delete(BASE_URL + "/{id}", TASK_ID))
                .andExpect(status().isNoContent());

        verify(taskService, times(1)).deleteTask(TASK_ID);
    }
}
