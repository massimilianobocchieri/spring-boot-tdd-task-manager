package com.linkedin.taskmanager.repository;

import com.linkedin.taskmanager.model.Task;
import org.junit.jupiter.api.Test;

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

    }
}
