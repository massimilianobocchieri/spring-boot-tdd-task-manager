package com.linkedin.taskmanager.repository;

import com.linkedin.taskmanager.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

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
        Task task = new Task();
        task.setTitle("Test task");
        task.setStatus("To do");

        //act
        Task savedTask = taskRepository.save(task);

        //assert
        assertNotNull(savedTask);
        assertEquals("Test task", savedTask.getTitle());
        assertEquals("To do", savedTask.getStatus());
    }

    @Test
    void testDeleteTask() {
        //assert
        Task task = new Task();
        task.setTitle("Task to delete");
        task.setStatus("Done");
        Task savedTask = taskRepository.save(task);

        //act
        taskRepository.delete(savedTask);
        Optional<Task> deletedTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(deletedTask.isPresent());
    }
}
