package com.atharva.taskflow.execution;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.resource.ResourceManager;
import com.atharva.taskflow.scheduler.TaskScheduler;
import com.atharva.taskflow.service.TaskManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExecutionEngineTest {

    private TaskManager taskManager;
    private TaskScheduler scheduler;
    private ResourceManager resources;
    private ExecutionEngine engine;

    private Task task1;
    private Task task2;
    private Task task3;

    @BeforeEach
    void setUp() {

        taskManager = new TaskManager();

        scheduler = new TaskScheduler(Long.MAX_VALUE);

        resources = new ResourceManager(8, 16384);

        engine = new ExecutionEngine(
                taskManager,
                scheduler,
                resources
        );

        // Short durations for fast automated testing
        task1 = new Task(
                101, "AI Training",
                TaskPriority.HIGH, 4, 8192, 10);

        task2 = new Task(
                102, "Database Backup",
                TaskPriority.MEDIUM, 2, 4096, 10);

        task3 = new Task(
                103, "Emergency Recovery",
                TaskPriority.CRITICAL, 1, 1024, 10);
    }

    // Test 1: Successful task submission
    @Test
    void shouldSubmitTaskSuccessfully() {

        engine.submitTask(task1);

        assertEquals(1, taskManager.getTotalTasks());
        assertEquals(1, scheduler.getQueueSize());

        assertEquals(TaskStatus.QUEUED,
                task1.getStatus());

        assertSame(task1, scheduler.peekNextTask());
    }

    // Test 2: Reject null task
    @Test
    void shouldRejectNullTask() {

        assertThrows(IllegalArgumentException.class,
                () -> engine.submitTask(null));

        assertEquals(0, taskManager.getTotalTasks());
    }

    // Test 3: Reject duplicate submission
    @Test
    void shouldRejectDuplicateSubmission() {

        engine.submitTask(task1);

        assertThrows(IllegalStateException.class,
                () -> engine.submitTask(task1));

        assertEquals(1, taskManager.getTotalTasks());
        assertEquals(1, scheduler.getQueueSize());
    }

    // Test 4: Reject impossible workload
    @Test
    void shouldRejectTaskExceedingCapacity() {

        Task largeTask = new Task(
                104, "Large AI Training",
                TaskPriority.HIGH, 16, 32768, 10);

        assertThrows(IllegalArgumentException.class,
                () -> engine.submitTask(largeTask));

        assertEquals(0, taskManager.getTotalTasks());
        assertTrue(scheduler.isEmpty());

        assertEquals(TaskStatus.PENDING,
                largeTask.getStatus());
    }

    // Test 5: Empty queue execution
    @Test
    void shouldReturnFalseWhenQueueIsEmpty() {

        assertFalse(engine.executeNextTask());
    }

    // Test 6: Successful execution
    @Test
    void shouldExecuteTaskSuccessfully() {

        engine.submitTask(task1);

        assertTrue(engine.executeNextTask());

        assertEquals(TaskStatus.COMPLETED,
                task1.getStatus());

        assertNotNull(task1.getStartedAt());
        assertNotNull(task1.getCompletedAt());

        assertTrue(scheduler.isEmpty());
    }

    // Test 7: Automatic resource recovery
    @Test
    void shouldReleaseResourcesAfterExecution() {

        engine.submitTask(task1);

        engine.executeNextTask();

        assertEquals(8, resources.getAvailableCpu());

        assertEquals(16384,
                resources.getAvailableRam());

        assertEquals(0,
                resources.getAllocatedTaskCount());
    }

    // Test 8: Execute highest priority first
    @Test
    void shouldExecuteHighestPriorityFirst() {

        engine.submitTask(task1);
        engine.submitTask(task2);
        engine.submitTask(task3);

        engine.executeNextTask();

        assertEquals(TaskStatus.COMPLETED,
                task3.getStatus());

        assertEquals(TaskStatus.QUEUED,
                task1.getStatus());

        assertEquals(TaskStatus.QUEUED,
                task2.getStatus());

        assertEquals(2, scheduler.getQueueSize());
    }

    // Test 9: Execute all tasks
    @Test
    void shouldExecuteAllTasks() {

        engine.submitTask(task1);
        engine.submitTask(task2);
        engine.submitTask(task3);

        engine.executeAllTasks();

        assertEquals(TaskStatus.COMPLETED,
                task1.getStatus());

        assertEquals(TaskStatus.COMPLETED,
                task2.getStatus());

        assertEquals(TaskStatus.COMPLETED,
                task3.getStatus());

        assertTrue(scheduler.isEmpty());

        assertEquals(8, resources.getAvailableCpu());
        assertEquals(16384, resources.getAvailableRam());
    }

    // Test 10: Skip cancelled task
    @Test
    void shouldSkipCancelledTask() {

        engine.submitTask(task1);
        engine.submitTask(task3);

        taskManager.cancelTask(103);

        engine.executeAllTasks();

        assertEquals(TaskStatus.CANCELLED,
                task3.getStatus());

        assertNull(task3.getStartedAt());

        assertEquals(TaskStatus.COMPLETED,
                task1.getStatus());

        assertTrue(scheduler.isEmpty());
    }

    // Test 11: Insufficient available resources
    @Test
    void shouldKeepTaskQueuedWhenResourcesUnavailable() {

        Task occupyingTask = new Task(
                105, "Existing Workload",
                TaskPriority.HIGH, 8, 16384, 10);

        resources.allocate(occupyingTask);

        engine.submitTask(task1);

        assertFalse(engine.executeNextTask());

        assertEquals(TaskStatus.QUEUED,
                task1.getStatus());

        assertEquals(1, scheduler.getQueueSize());

        resources.release(occupyingTask);

        assertTrue(engine.executeNextTask());

        assertEquals(TaskStatus.COMPLETED,
                task1.getStatus());
    }

    // Test 12: Interrupted execution
    @Test
    void shouldRecoverResourcesAfterInterruption() {

        engine.submitTask(task1);

        try {

            Thread.currentThread().interrupt();

            boolean result = engine.executeNextTask();

            assertFalse(result);

            assertEquals(TaskStatus.FAILED,
                    task1.getStatus());

            assertTrue(
                    Thread.currentThread().isInterrupted());

            assertEquals(8, resources.getAvailableCpu());

            assertEquals(16384,
                    resources.getAvailableRam());

            assertEquals(0,
                    resources.getAllocatedTaskCount());

        } finally {

            // Clear interrupt flag for subsequent tests
            Thread.interrupted();
        }
    }
}