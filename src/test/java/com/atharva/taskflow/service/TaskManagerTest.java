package com.atharva.taskflow.service;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskManagerTest {

    private TaskManager taskManager;

    private Task task1;
    private Task task2;
    private Task task3;

    @BeforeEach
    void setUp() {

        taskManager = new TaskManager();

        task1 = new Task(
                101, "AI Training",
                TaskPriority.HIGH, 4, 8192, 5000);

        task2 = new Task(
                102, "Database Backup",
                TaskPriority.MEDIUM, 2, 4096, 3000);

        task3 = new Task(
                103, "Image Processing",
                TaskPriority.HIGH, 2, 2048, 2000);
    }

    // Test 1: Empty registry
    @Test
    void shouldInitiallyHaveZeroTasks() {

        assertEquals(0, taskManager.getTotalTasks());
        assertTrue(taskManager.getAllTasks().isEmpty());
    }

    // Test 2: Register task
    @Test
    void shouldRegisterTaskSuccessfully() {

        taskManager.registerTask(task1);

        assertEquals(1, taskManager.getTotalTasks());
        assertTrue(taskManager.taskExists(101));
    }

    // Test 3: Register multiple tasks
    @Test
    void shouldRegisterMultipleTasks() {

        taskManager.registerTask(task1);
        taskManager.registerTask(task2);
        taskManager.registerTask(task3);

        assertEquals(3, taskManager.getTotalTasks());
    }

    // Test 4: Reject duplicate task IDs
    @Test
    void shouldRejectDuplicateTaskId() {

        taskManager.registerTask(task1);

        Task duplicateTask = new Task(
                101, "Duplicate Task",
                TaskPriority.LOW, 1, 512, 1000);

        assertThrows(IllegalArgumentException.class,
                () -> taskManager.registerTask(duplicateTask));

        assertEquals(1, taskManager.getTotalTasks());
        assertSame(task1, taskManager.getTaskById(101));
    }

    // Test 5: Reject null tasks
    @Test
    void shouldRejectNullTask() {

        assertThrows(IllegalArgumentException.class,
                () -> taskManager.registerTask(null));
    }

    // Test 6: Retrieve existing task
    @Test
    void shouldRetrieveTaskById() {

        taskManager.registerTask(task1);

        Task result = taskManager.getTaskById(101);

        assertSame(task1, result);
        assertEquals("AI Training", result.getTaskName());
    }

    // Test 7: Reject missing task ID
    @Test
    void shouldRejectNonExistingTask() {

        assertThrows(IllegalArgumentException.class,
                () -> taskManager.getTaskById(999));
    }

    // Test 8: Check task existence
    @Test
    void shouldCheckTaskExistence() {

        taskManager.registerTask(task1);

        assertTrue(taskManager.taskExists(101));
        assertFalse(taskManager.taskExists(999));
    }

    // Test 9: Cancel a registered task
    @Test
    void shouldCancelTaskSuccessfully() {

        taskManager.registerTask(task1);

        taskManager.cancelTask(101);

        assertEquals(TaskStatus.CANCELLED,
                task1.getStatus());

        assertEquals(1, taskManager.getTotalTasks());
    }

    // Test 10: Cancel missing task
    @Test
    void shouldRejectCancellationOfMissingTask() {

        assertThrows(IllegalArgumentException.class,
                () -> taskManager.cancelTask(999));
    }

    // Test 11: Retrieve all tasks
    @Test
    void shouldReturnAllTasks() {

        taskManager.registerTask(task1);
        taskManager.registerTask(task2);

        List<Task> tasks = taskManager.getAllTasks();

        assertEquals(2, tasks.size());
        assertTrue(tasks.contains(task1));
        assertTrue(tasks.contains(task2));
    }

    // Test 12: Filter by status
    @Test
    void shouldFilterTasksByStatus() {

        taskManager.registerTask(task1);
        taskManager.registerTask(task2);

        task1.queue();
        task1.start();

        List<Task> runningTasks =
                taskManager.getTasksByStatus(
                        TaskStatus.RUNNING);

        assertEquals(1, runningTasks.size());
        assertTrue(runningTasks.contains(task1));
    }

    // Test 13: Filter by priority
    @Test
    void shouldFilterTasksByPriority() {

        taskManager.registerTask(task1);
        taskManager.registerTask(task2);
        taskManager.registerTask(task3);

        List<Task> highPriorityTasks =
                taskManager.getTasksByPriority(
                        TaskPriority.HIGH);

        assertEquals(2, highPriorityTasks.size());
        assertTrue(highPriorityTasks.contains(task1));
        assertTrue(highPriorityTasks.contains(task3));
    }

    // Test 14: Reject null status
    @Test
    void shouldRejectNullStatus() {

        assertThrows(IllegalArgumentException.class,
                () -> taskManager.getTasksByStatus(null));
    }

    // Test 15: Reject null priority
    @Test
    void shouldRejectNullPriority() {

        assertThrows(IllegalArgumentException.class,
                () -> taskManager.getTasksByPriority(null));
    }

    // Test 16: Prevent external list modification
    @Test
    void shouldReturnUnmodifiableTaskList() {

        taskManager.registerTask(task1);

        List<Task> tasks = taskManager.getAllTasks();

        assertThrows(UnsupportedOperationException.class,
                () -> tasks.add(task2));

        assertEquals(1, taskManager.getTotalTasks());
    }
}