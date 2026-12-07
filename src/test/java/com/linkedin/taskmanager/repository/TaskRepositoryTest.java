package com.linkedin.taskmanager.repository;

import com.linkedin.taskmanager.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    // Integration slice test using a real TaskRepository backed by an in-memory H2 database
    @Autowired
    TaskRepository taskRepository;

    private Task defaultTask;

    @BeforeEach
    void setUp() {
        defaultTask = new Task("Test task", "To do");
    }

    @Test
    void shouldSaveTask() {
        //act
        Task savedTask = taskRepository.save(defaultTask);

        //assert
        assertNotNull(savedTask);
        assertNotNull(savedTask.getId());
        assertEquals("Test task", savedTask.getTitle());
        assertEquals("To do", savedTask.getStatus());
    }

    @Test
    void shouldUpdateTaskStatus() {
        //arrange
        Task savedTask = taskRepository.saveAndFlush(defaultTask);

        //act
        savedTask.setStatus("Done");
        taskRepository.save(savedTask);
        Optional<Task> updatedTask = taskRepository.findById(savedTask.getId());

        //assert
        assertTrue(updatedTask.isPresent());
        assertEquals("Done", updatedTask.get().getStatus());
    }

    @Test
    void shouldDeleteTask() {
        // arrange
        Task savedTask = taskRepository.save(defaultTask);

        // act
        taskRepository.delete(savedTask);
        Optional<Task> deletedTask = taskRepository.findById(savedTask.getId());

        // assert
        assertTrue(deletedTask.isEmpty());
    }

    @Test
    void shouldFindAllTasks() {
        // arrange
        taskRepository.save(defaultTask);
        taskRepository.save(new Task("Task 2", "Done"));

        // act
        List<Task> tasks = taskRepository.findAll();

        // assert
        assertEquals(2, tasks.size());
    }

    @Test
    void shouldFindTaskById() {
        // arrange
        Task savedTask = taskRepository.save(defaultTask);

        // act
        Optional<Task> foundTask = taskRepository.findById(savedTask.getId());

        // assert
        assertTrue(foundTask.isPresent());
        assertEquals(savedTask.getId(), foundTask.get().getId());
        assertEquals("Test task", foundTask.get().getTitle());
        assertEquals("To do", foundTask.get().getStatus());
    }
}
