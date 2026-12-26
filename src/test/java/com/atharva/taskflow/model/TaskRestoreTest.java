package com.atharva.taskflow.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TaskRestoreTest {

    private static final Instant CREATED =
            Instant.parse("2026-12-26T10:00:00Z");

    private static final Instant QUEUED =
            CREATED.plusSeconds(2);

    private static final Instant STARTED =
            CREATED.plusSeconds(5);

    private static final Instant COMPLETED =
            CREATED.plusSeconds(15);

    // =========================================
    // Helper Method
    // =========================================

    private Task restoreTask(
            TaskStatus status,
            Instant queuedAt,
            Instant startedAt,
            Instant completedAt) {

        return Task.restore(
                101,
                "AI Model Training",
                TaskPriority.HIGH,
                status,
                4,
                8192,
                10000,
                CREATED,
                queuedAt,
                startedAt,
                completedAt
        );
    }

    // =========================================
    // Valid Restoration Tests
    // =========================================

    @Test
    void shouldRestorePendingTask() {

        Task task = restoreTask(
                TaskStatus.PENDING,
                null, null, null
        );

        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(CREATED, task.getCreatedAt());
        assertNull(task.getQueuedAt());
        assertNull(task.getStartedAt());
        assertNull(task.getCompletedAt());
    }

    @Test
    void shouldRestoreQueuedTask() {

        Task task = restoreTask(
                TaskStatus.QUEUED,
                QUEUED, null, null
        );

        assertEquals(TaskStatus.QUEUED, task.getStatus());
        assertEquals(QUEUED, task.getQueuedAt());
        assertNull(task.getStartedAt());
        assertNull(task.getCompletedAt());
    }

    @Test
    void shouldRestoreRunningTask() {

        Task task = restoreTask(
                TaskStatus.RUNNING,
                QUEUED, STARTED, null
        );

        assertEquals(TaskStatus.RUNNING, task.getStatus());
        assertEquals(STARTED, task.getStartedAt());
        assertNull(task.getCompletedAt());
    }

    @Test
    void shouldRestoreCompletedTask() {

        Task task = restoreTask(
                TaskStatus.COMPLETED,
                QUEUED, STARTED, COMPLETED
        );

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertEquals(CREATED, task.getCreatedAt());
        assertEquals(QUEUED, task.getQueuedAt());
        assertEquals(STARTED, task.getStartedAt());
        assertEquals(COMPLETED, task.getCompletedAt());
    }

    @Test
    void shouldRestoreFailedTask() {

        Task task = restoreTask(
                TaskStatus.FAILED,
                QUEUED, STARTED, COMPLETED
        );

        assertEquals(TaskStatus.FAILED, task.getStatus());
        assertEquals(COMPLETED, task.getCompletedAt());
    }

    @Test
    void shouldRestoreCancelledPendingTask() {

        Task task = restoreTask(
                TaskStatus.CANCELLED,
                null, null, COMPLETED
        );

        assertEquals(TaskStatus.CANCELLED, task.getStatus());
        assertNull(task.getQueuedAt());
        assertNull(task.getStartedAt());
        assertEquals(COMPLETED, task.getCompletedAt());
    }

    @Test
    void shouldRestoreCancelledQueuedTask() {

        Task task = restoreTask(
                TaskStatus.CANCELLED,
                QUEUED, null, COMPLETED
        );

        assertEquals(TaskStatus.CANCELLED, task.getStatus());
        assertEquals(QUEUED, task.getQueuedAt());
        assertNull(task.getStartedAt());
    }

    @Test
    void shouldRestoreCancelledRunningTask() {

        Task task = restoreTask(
                TaskStatus.CANCELLED,
                QUEUED, STARTED, COMPLETED
        );

        assertEquals(TaskStatus.CANCELLED, task.getStatus());
        assertEquals(STARTED, task.getStartedAt());
        assertEquals(COMPLETED, task.getCompletedAt());
    }

    // =========================================
    // Data Integrity Tests
    // =========================================

    @Test
    void shouldPreserveAllTaskProperties() {

        Task task = restoreTask(
                TaskStatus.COMPLETED,
                QUEUED, STARTED, COMPLETED
        );

        assertEquals(101, task.getTaskId());
        assertEquals("AI Model Training", task.getTaskName());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(4, task.getRequiredCpu());
        assertEquals(8192, task.getRequiredRam());
        assertEquals(10000, task.getExecutionTime());
    }

    @Test
    void shouldPreserveOriginalCreationTime() {

        Task task = restoreTask(
                TaskStatus.PENDING,
                null, null, null
        );

        assertEquals(CREATED, task.getCreatedAt());
    }

    // =========================================
    // Invalid Lifecycle Tests
    // =========================================

    @Test
    void shouldRejectNullStatus() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        null, null, null, null
                ));
    }

    @Test
    void shouldRejectNullCreationTime() {

        assertThrows(IllegalArgumentException.class,
                () -> Task.restore(
                        101,
                        "AI Model Training",
                        TaskPriority.HIGH,
                        TaskStatus.PENDING,
                        4, 8192, 10000,
                        null, null, null, null
                ));
    }

    @Test
    void shouldRejectPendingTaskWithQueueTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.PENDING,
                        QUEUED, null, null
                ));
    }

    @Test
    void shouldRejectQueuedTaskWithoutQueueTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.QUEUED,
                        null, null, null
                ));
    }

    @Test
    void shouldRejectRunningTaskWithoutStartTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.RUNNING,
                        QUEUED, null, null
                ));
    }

    @Test
    void shouldRejectCompletedTaskWithoutCompletionTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.COMPLETED,
                        QUEUED, STARTED, null
                ));
    }

    @Test
    void shouldRejectFailedTaskWithoutStartTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.FAILED,
                        QUEUED, null, COMPLETED
                ));
    }

    @Test
    void shouldRejectCancelledTaskWithoutCompletionTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.CANCELLED,
                        QUEUED, STARTED, null
                ));
    }

    @Test
    void shouldRejectCancelledTaskWithStartButNoQueueTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.CANCELLED,
                        null, STARTED, COMPLETED
                ));
    }

    // =========================================
    // Timestamp Validation Tests
    // =========================================

    @Test
    void shouldRejectQueueTimeBeforeCreation() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.QUEUED,
                        CREATED.minusSeconds(1),
                        null, null
                ));
    }

    @Test
    void shouldRejectStartTimeBeforeQueueTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.RUNNING,
                        QUEUED,
                        CREATED.plusSeconds(1),
                        null
                ));
    }

    @Test
    void shouldRejectCompletionBeforeStartTime() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.COMPLETED,
                        QUEUED,
                        STARTED,
                        STARTED.minusSeconds(1)
                ));
    }

    @Test
    void shouldRejectCancellationBeforeCreation() {

        assertThrows(IllegalArgumentException.class,
                () -> restoreTask(
                        TaskStatus.CANCELLED,
                        null,
                        null,
                        CREATED.minusSeconds(1)
                ));
    }

    @Test
    void shouldAllowEqualTimestamps() {

        Task task = restoreTask(
                TaskStatus.COMPLETED,
                CREATED, CREATED, CREATED
        );

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    // =========================================
    // Database Compatibility Tests
    // =========================================

    @Test
    void shouldRejectTaskNameExceeding255Characters() {

        assertThrows(IllegalArgumentException.class,
                () -> new Task(
                        101,
                        "A".repeat(256),
                        TaskPriority.HIGH,
                        4, 8192, 10000
                ));
    }

    @Test
    void shouldAcceptTaskNameWith255Characters() {

        Task task = new Task(
                101,
                "A".repeat(255),
                TaskPriority.HIGH,
                4, 8192, 10000
        );

        assertEquals(255, task.getTaskName().length());
    }

    // =========================================
    // Restored Task Behaviour Tests
    // =========================================

    @Test
    void shouldAllowRestoredPendingTaskToQueue() {

        Task task = restoreTask(
                TaskStatus.PENDING,
                null, null, null
        );

        task.queue();

        assertEquals(TaskStatus.QUEUED, task.getStatus());
    }

    @Test
    void shouldAllowRestoredQueuedTaskToStart() {

        Task task = restoreTask(
                TaskStatus.QUEUED,
                QUEUED, null, null
        );

        task.start();

        assertEquals(TaskStatus.RUNNING, task.getStatus());
    }

    @Test
    void shouldAllowRestoredRunningTaskToComplete() {

        Task task = restoreTask(
                TaskStatus.RUNNING,
                QUEUED, STARTED, null
        );

        task.complete();

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    void shouldPreventModificationOfRestoredTerminalTask() {

        Task task = restoreTask(
                TaskStatus.COMPLETED,
                QUEUED, STARTED, COMPLETED
        );

        assertThrows(IllegalStateException.class, task::queue);
        assertThrows(IllegalStateException.class, task::start);
        assertThrows(IllegalStateException.class, task::complete);
        assertThrows(IllegalStateException.class, task::fail);
        assertThrows(IllegalStateException.class, task::cancel);
    }
}