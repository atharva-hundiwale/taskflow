package com.atharva.taskflow.analytics;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.service.TaskManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PerformanceAnalyticsTest {

    private TaskManager taskManager;
    private PerformanceAnalytics analytics;

    private Task task1;
    private Task task2;

    @BeforeEach
    void setUp() {

        taskManager = new TaskManager();

        analytics = new PerformanceAnalytics(taskManager);

        task1 = createCompletedTask(
                101, 0, 1000, 3000);

        task2 = createCompletedTask(
                102, 500, 3000, 4000);
    }

    // Create tasks with predictable timestamps
    private Task createCompletedTask(
            long id,
            long queued,
            long started,
            long completed) {

        return new Task(
                id,
                "Test Task " + id,
                TaskPriority.HIGH,
                2,
                1024,
                1000) {

            @Override
            public TaskStatus getStatus() {
                return TaskStatus.COMPLETED;
            }

            @Override
            public Instant getQueuedAt() {
                return Instant.ofEpochMilli(queued);
            }

            @Override
            public Instant getStartedAt() {
                return Instant.ofEpochMilli(started);
            }

            @Override
            public Instant getCompletedAt() {
                return Instant.ofEpochMilli(completed);
            }
        };
    }

    // Register both test tasks
    private void registerCompletedTasks() {

        taskManager.registerTask(task1);
        taskManager.registerTask(task2);
    }

    // Test 1: Individual waiting time
    @Test
    void shouldCalculateWaitingTime() {

        assertEquals(1000L,
                analytics.getWaitingTime(task1));
    }

    // Test 2: Individual execution duration
    @Test
    void shouldCalculateActualExecutionTime() {

        assertEquals(2000L,
                analytics.getActualExecutionTime(task1));
    }

    // Test 3: Individual turnaround time
    @Test
    void shouldCalculateTurnaroundTime() {

        assertEquals(3000L,
                analytics.getTurnaroundTime(task1));
    }

    // Test 4: Average waiting time
    @Test
    void shouldCalculateAverageWaitingTime() {

        registerCompletedTasks();

        assertEquals(1750.0,
                analytics.getAverageWaitingTime(),
                0.001);
    }

    // Test 5: Average execution duration
    @Test
    void shouldCalculateAverageExecutionTime() {

        registerCompletedTasks();

        assertEquals(1500.0,
                analytics.getAverageExecutionTime(),
                0.001);
    }

    // Test 6: Average turnaround time
    @Test
    void shouldCalculateAverageTurnaroundTime() {

        registerCompletedTasks();

        assertEquals(3250.0,
                analytics.getAverageTurnaroundTime(),
                0.001);
    }

    // Test 7: Maximum waiting time
    @Test
    void shouldCalculateMaximumWaitingTime() {

        registerCompletedTasks();

        assertEquals(2500L,
                analytics.getMaximumWaitingTime());
    }

    // Test 8: Minimum waiting time
    @Test
    void shouldCalculateMinimumWaitingTime() {

        registerCompletedTasks();

        assertEquals(1000L,
                analytics.getMinimumWaitingTime());
    }

    // Test 9: Completion rate
    @Test
    void shouldCalculateCompletionRate() {

        registerCompletedTasks();

        assertEquals(100.0,
                analytics.getCompletionRate(),
                0.001);
    }

    // Test 10: Failure rate
    @Test
    void shouldCalculateFailureRate() {

        taskManager.registerTask(task1);

        Task failedTask = new Task(
                103, "Failed Task",
                TaskPriority.HIGH, 2, 1024, 1000);

        failedTask.queue();
        failedTask.start();
        failedTask.fail();

        taskManager.registerTask(failedTask);

        assertEquals(50.0,
                analytics.getFailureRate(),
                0.001);

        assertEquals(50.0,
                analytics.getCompletionRate(),
                0.001);
    }

    // Test 11: Throughput calculation
    @Test
    void shouldCalculateThroughput() {

        registerCompletedTasks();

        assertEquals(0.5,
                analytics.getThroughput(),
                0.001);
    }

    // Test 12: Empty registry
    @Test
    void shouldHandleEmptyRegistry() {

        assertEquals(0.0,
                analytics.getAverageWaitingTime());

        assertEquals(0.0,
                analytics.getAverageExecutionTime());

        assertEquals(0.0,
                analytics.getAverageTurnaroundTime());

        assertEquals(0.0,
                analytics.getCompletionRate());

        assertEquals(0.0,
                analytics.getFailureRate());

        assertEquals(0.0,
                analytics.getThroughput());
    }

    // Test 13: Missing execution timestamps
    @Test
    void shouldRejectIncompleteTaskTiming() {

        Task pendingTask = new Task(
                104, "Pending Task",
                TaskPriority.LOW, 1, 512, 1000);

        assertThrows(IllegalStateException.class,
                () -> analytics.getWaitingTime(pendingTask));

        assertThrows(IllegalStateException.class,
                () -> analytics.getActualExecutionTime(
                        pendingTask));

        assertThrows(IllegalStateException.class,
                () -> analytics.getTurnaroundTime(
                        pendingTask));
    }

    // Test 14: Reject null task
    @Test
    void shouldRejectNullTask() {

        assertThrows(NullPointerException.class,
                () -> analytics.getWaitingTime(null));
    }

    // Test 15: Exclude cancelled tasks from timing averages
    @Test
    void shouldExcludeCancelledTasksFromAverages() {

        taskManager.registerTask(task1);

        Task cancelledTask = new Task(
                105, "Cancelled Task",
                TaskPriority.LOW, 1, 512, 1000);

        cancelledTask.cancel();

        taskManager.registerTask(cancelledTask);

        assertEquals(1000.0,
                analytics.getAverageWaitingTime(),
                0.001);

        assertEquals(50.0,
                analytics.getCompletionRate(),
                0.001);
    }

    // Test 16: Prevent division by zero
    @Test
    void shouldHandleZeroDurationThroughput() {

        Task instantTask = createCompletedTask(
                106, 1000, 1000, 1000);

        taskManager.registerTask(instantTask);

        assertEquals(0.0,
                analytics.getThroughput(),
                0.001);
    }
}