package com.atharva.taskflow.scheduler;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskSchedulerTest {

    private TaskScheduler scheduler;

    private Task lowTask;
    private Task mediumTask;
    private Task highTask;
    private Task criticalTask;

    @BeforeEach
    void setUp() {

        // Prevent aging from affecting ordering tests
        scheduler = new TaskScheduler(Long.MAX_VALUE);

        lowTask = new Task(
                101, "Log Cleanup",
                TaskPriority.LOW, 1, 512, 1000);

        mediumTask = new Task(
                102, "Database Backup",
                TaskPriority.MEDIUM, 2, 4096, 2000);

        highTask = new Task(
                103, "AI Training",
                TaskPriority.HIGH, 4, 8192, 3000);

        criticalTask = new Task(
                104, "Emergency Recovery",
                TaskPriority.CRITICAL, 1, 1024, 1000);
    }

    // Test 1: Initially empty queue
    @Test
    void shouldInitiallyHaveEmptyQueue() {

        assertTrue(scheduler.isEmpty());
        assertEquals(0, scheduler.getQueueSize());
    }

    // Test 2: Successful task submission
    @Test
    void shouldSubmitTaskSuccessfully() {

        scheduler.submitTask(lowTask);

        assertEquals(1, scheduler.getQueueSize());

        assertEquals(TaskStatus.QUEUED,
                lowTask.getStatus());
    }

    // Test 3: Reject null task
    @Test
    void shouldRejectNullTask() {

        assertThrows(IllegalArgumentException.class,
                () -> scheduler.submitTask(null));
    }

    // Test 4: Prevent duplicate submission
    @Test
    void shouldRejectDuplicateSubmission() {

        scheduler.submitTask(highTask);

        assertThrows(IllegalStateException.class,
                () -> scheduler.submitTask(highTask));

        assertEquals(1, scheduler.getQueueSize());
    }

    // Test 5: Highest priority executes first
    @Test
    void shouldSelectCriticalTaskFirst() {

        scheduler.submitTask(lowTask);
        scheduler.submitTask(mediumTask);
        scheduler.submitTask(highTask);
        scheduler.submitTask(criticalTask);

        assertSame(criticalTask,
                scheduler.getNextTask());
    }

    // Test 6: Complete priority ordering
    @Test
    void shouldFollowPriorityOrder() {

        scheduler.submitTask(mediumTask);
        scheduler.submitTask(lowTask);
        scheduler.submitTask(criticalTask);
        scheduler.submitTask(highTask);

        assertSame(criticalTask,
                scheduler.getNextTask());

        assertSame(highTask,
                scheduler.getNextTask());

        assertSame(mediumTask,
                scheduler.getNextTask());

        assertSame(lowTask,
                scheduler.getNextTask());

        assertTrue(scheduler.isEmpty());
    }

    // Test 7: FIFO for equal priority
    @Test
    void shouldFollowFIFOForEqualPriority() {

        Task anotherHighTask = new Task(
                105, "Image Processing",
                TaskPriority.HIGH, 2, 2048, 2000);

        // Submit in reverse creation order
        scheduler.submitTask(anotherHighTask);
        scheduler.submitTask(highTask);

        assertSame(anotherHighTask,
                scheduler.getNextTask());

        assertSame(highTask,
                scheduler.getNextTask());
    }

    // Test 8: Peek does not remove task
    @Test
    void shouldPeekWithoutRemovingTask() {

        scheduler.submitTask(highTask);

        assertSame(highTask,
                scheduler.peekNextTask());

        assertEquals(1, scheduler.getQueueSize());
    }

    // Test 9: Retrieve and remove task
    @Test
    void shouldRemoveRetrievedTask() {

        scheduler.submitTask(highTask);

        scheduler.getNextTask();

        assertEquals(0, scheduler.getQueueSize());
        assertTrue(scheduler.isEmpty());
    }

    // Test 10: Skip cancelled tasks
    @Test
    void shouldSkipCancelledTasks() {

        scheduler.submitTask(criticalTask);
        scheduler.submitTask(lowTask);

        criticalTask.cancel();

        assertSame(lowTask,
                scheduler.getNextTask());

        assertTrue(scheduler.isEmpty());
    }

    // Test 11: Ignore cancelled tasks in queue size
    @Test
    void shouldIgnoreCancelledTasksInQueueSize() {

        scheduler.submitTask(lowTask);
        scheduler.submitTask(mediumTask);
        scheduler.submitTask(highTask);

        mediumTask.cancel();

        assertEquals(2, scheduler.getQueueSize());
    }

    // Test 12: Empty queue retrieval
    @Test
    void shouldReturnNullForEmptyQueue() {

        assertNull(scheduler.getNextTask());
        assertNull(scheduler.peekNextTask());
    }

    // Test 13: Reject completed task
    @Test
    void shouldRejectCompletedTask() {

        highTask.queue();
        highTask.start();
        highTask.complete();

        assertThrows(IllegalStateException.class,
                () -> scheduler.submitTask(highTask));
    }

    // Test 14: Remove selected task
    @Test
    void shouldRemoveSelectedTask() {

        scheduler.submitTask(lowTask);
        scheduler.submitTask(criticalTask);

        Task selectedTask = scheduler.peekNextTask();

        scheduler.removeSelectedTask(selectedTask);

        assertEquals(1, scheduler.getQueueSize());

        assertSame(lowTask,
                scheduler.peekNextTask());
    }

    // Test 15: Reject incorrect task removal
    @Test
    void shouldRejectIncorrectTaskRemoval() {

        scheduler.submitTask(lowTask);
        scheduler.submitTask(criticalTask);

        assertThrows(IllegalStateException.class,
                () -> scheduler.removeSelectedTask(lowTask));

        assertEquals(2, scheduler.getQueueSize());

        assertSame(criticalTask,
                scheduler.peekNextTask());
    }

    // Test 16: All tasks cancelled
    @Test
    void shouldBeEmptyWhenAllTasksCancelled() {

        scheduler.submitTask(lowTask);
        scheduler.submitTask(highTask);

        lowTask.cancel();
        highTask.cancel();

        assertTrue(scheduler.isEmpty());
        assertNull(scheduler.getNextTask());
        assertEquals(0, scheduler.getQueueSize());
    }
}