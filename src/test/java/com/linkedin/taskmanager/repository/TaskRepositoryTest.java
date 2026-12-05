package com.linkedin.taskmanager.repository;

import com.linkedin.taskmanager.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
public class TaskRepositoryTest {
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

    }
}
