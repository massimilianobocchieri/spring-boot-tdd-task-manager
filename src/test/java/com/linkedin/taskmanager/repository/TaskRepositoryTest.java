package com.linkedin.taskmanager.repository;

import com.linkedin.taskmanager.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class TaskRepositoryTest {

    //This is an INTEGRATION TEST, using Repository not as a mock but as a real injection even if an h2 in memory
    //A Unit Test would have used a mock and not annotated the Test class as @DataJpaTest
    @Autowired
    TaskRepository taskRepository;

    @Test
    void testSaveTask() {
        //arrange
        Task task = new Task("Test task", "To do");

        //act
        Task savedTask = taskRepository.save(task);

        //assert
        assertNotNull(savedTask);
        assertEquals("Test task", savedTask.getTitle());
        assertEquals("To do", savedTask.getStatus());
    }

    @Test
    void testUpdateTaskStatus() {
        //arrange
        Task task = new Task("Test task", "To do");
        taskRepository.save(task);

        //act
        task.setStatus("Done");
        taskRepository.save(task);
        Optional<Task> optionalTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(optionalTask.isEmpty());
        assertEquals("Done", optionalTask.get().getStatus());
    }

    @Test
    void testDeleteTask() {
        //assert
        Task task = new Task("Task to delete", "Done");
        Task savedTask = taskRepository.save(task);

        //act
        taskRepository.delete(savedTask);
        Optional<Task> deletedTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(deletedTask.isPresent());
    }

    @Test
    void findAllTasks() {
        //arrange
        Task task1 = new Task("Task 1", "To do");
        taskRepository.save(task1);

        Task task2 = new Task("Task 2", "Done");
        taskRepository.save(task2);

        //act
        List<Task> tasks = taskRepository.findAll();

        //assert
        assertEquals(2, tasks.size());
    }

    @Test
    void findTaskById() {
        //arrange
        Task task = new Task("Test task", "To do");
        Task savedTask = taskRepository.save(task);

        //act
        Optional<Task> optionalTask = taskRepository.findById(savedTask.getId());

        //assert
        assertFalse(optionalTask.isEmpty());
        assertEquals(task.getId(), optionalTask.get().getId());
        assertEquals("Test task", optionalTask.get().getTitle());
        assertEquals("To do", optionalTask.get().getStatus());


    }
}
