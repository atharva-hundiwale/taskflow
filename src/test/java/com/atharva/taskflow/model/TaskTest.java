package com.atharva.taskflow.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private Task task;

    // Create a fresh task before every test
    @BeforeEach
    void setUp() {

        task = new Task(
                101,
                "AI Model Training",
                TaskPriority.HIGH,
                4,
                8192,
                5000
        );
    }

    // Test 1: Successful task creation
    @Test
    void shouldCreateTaskSuccessfully() {

        assertEquals(101L, task.getTaskId());
        assertEquals("AI Model Training", task.getTaskName());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(4, task.getRequiredCpu());
        assertEquals(8192, task.getRequiredRam());
        assertEquals(5000L, task.getExecutionTime());
    }

    // Test 2: Initial task status
    @Test
    void shouldHavePendingStatusInitially() {

        assertEquals(TaskStatus.PENDING, task.getStatus());

        assertNotNull(task.getCreatedAt());
        assertNull(task.getQueuedAt());
        assertNull(task.getStartedAt());
        assertNull(task.getCompletedAt());
    }

    // Test 3: Reject invalid task ID
    @Test
    void shouldRejectInvalidTaskId() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Task(
                    -1, "Invalid Task",
                    TaskPriority.HIGH, 2, 1024, 1000);
        });
    }

    // Test 4: Reject blank task name
    @Test
    void shouldRejectBlankTaskName() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Task(
                    102, "   ",
                    TaskPriority.HIGH, 2, 1024, 1000);
        });
    }

    // Test 5: Reject null priority
    @Test
    void shouldRejectNullPriority() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Task(
                    102, "Invalid Task",
                    null, 2, 1024, 1000);
        });
    }

    // Test 6: Reject invalid CPU
    @Test
    void shouldRejectInvalidCpu() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Task(
                    102, "Invalid Task",
                    TaskPriority.HIGH, 0, 1024, 1000);
        });
    }

    // Test 7: Reject invalid RAM
    @Test
    void shouldRejectInvalidRam() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Task(
                    102, "Invalid Task",
                    TaskPriority.HIGH, 2, -512, 1000);
        });
    }

    // Test 8: Reject invalid execution time
    @Test
    void shouldRejectInvalidExecutionTime() {

        assertThrows(IllegalArgumentException.class, () -> {

            new Task(
                    102, "Invalid Task",
                    TaskPriority.HIGH, 2, 1024, 0);
        });
    }

    // Test 9: Queue task
    @Test
    void shouldQueueTaskSuccessfully() {

        task.queue();

        assertEquals(TaskStatus.QUEUED, task.getStatus());
        assertNotNull(task.getQueuedAt());
    }

    // Test 10: Start task
    @Test
    void shouldStartQueuedTask() {

        task.queue();
        task.start();

        assertEquals(TaskStatus.RUNNING, task.getStatus());
        assertNotNull(task.getStartedAt());
    }

    // Test 11: Complete task
    @Test
    void shouldCompleteRunningTask() {

        task.queue();
        task.start();
        task.complete();

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertNotNull(task.getCompletedAt());
    }

    // Test 12: Mark task as failed
    @Test
    void shouldFailRunningTask() {

        task.queue();
        task.start();
        task.fail();

        assertEquals(TaskStatus.FAILED, task.getStatus());
        assertNotNull(task.getCompletedAt());
    }

    // Test 13: Cancel task
    @Test
    void shouldCancelPendingTask() {

        task.cancel();

        assertEquals(TaskStatus.CANCELLED, task.getStatus());
        assertNotNull(task.getCompletedAt());
    }

    // Test 14: Prevent starting a pending task
    @Test
    void shouldNotStartPendingTask() {

        assertThrows(
                IllegalStateException.class,
                task::start
        );
    }

    // Test 15: Prevent double execution
    @Test
    void shouldNotStartTaskTwice() {

        task.queue();
        task.start();

        assertThrows(
                IllegalStateException.class,
                task::start
        );

        assertEquals(TaskStatus.RUNNING, task.getStatus());
    }

    // Test 16: Prevent completing a pending task
    @Test
    void shouldNotCompletePendingTask() {

        assertThrows(
                IllegalStateException.class,
                task::complete
        );
    }

    // Test 17: Prevent cancelling a completed task
    @Test
    void shouldNotCancelCompletedTask() {

        task.queue();
        task.start();
        task.complete();

        assertThrows(
                IllegalStateException.class,
                task::cancel
        );
    }

    // Test 18: Prevent restarting a cancelled task
    @Test
    void shouldNotRestartCancelledTask() {

        task.cancel();

        assertThrows(
                IllegalStateException.class,
                task::start
        );
    }

    // Test 19: Verify terminal state
    @Test
    void shouldIdentifyTerminalState() {

        task.queue();
        task.start();
        task.complete();

        assertTrue(task.getStatus().isTerminal());
    }

    // Test 20: Verify non-terminal state
    @Test
    void shouldIdentifyNonTerminalState() {

        task.queue();

        assertFalse(task.getStatus().isTerminal());
    }
}