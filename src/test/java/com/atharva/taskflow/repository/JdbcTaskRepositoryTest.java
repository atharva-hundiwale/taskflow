package com.atharva.taskflow.repository;

import com.atharva.taskflow.config.DatabaseConnection;
import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.temporal.ChronoUnit;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(
        named = "TASKFLOW_DB_PASSWORD",
        matches = ".+"
)
@EnabledIfEnvironmentVariable(
        named = "TASKFLOW_DB_URL",
        matches = "jdbc:mysql://localhost:3306/taskflow_test"
)
class JdbcTaskRepositoryTest {

    private JdbcTaskRepository repository;

    private final List<Long> insertedIds = new ArrayList<>();

    private long taskId;
    private long sequence;

    // =========================================
    // Test Setup
    // =========================================

    @BeforeEach
    void setUp() throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            assertEquals(
                    "taskflow_test",
                    connection.getCatalog(),
                    "Tests must use the testing database"
            );
        }

        repository = new JdbcTaskRepository();

        taskId = ThreadLocalRandom.current()
                .nextLong(1, Long.MAX_VALUE - 10);

        sequence = ThreadLocalRandom.current()
                .nextLong(1, Long.MAX_VALUE - 10);
    }

    // =========================================
    // Test Cleanup
    // =========================================

    @AfterEach
    void tearDown() {

        for (Long id : insertedIds) {
            repository.deleteById(id);
        }

        insertedIds.clear();
    }

    // =========================================
    // Helper Methods
    // =========================================

    private Task createTask(long id) {

        return new Task(
                id,
                "AI Model Training",
                TaskPriority.HIGH,
                4,
                8192,
                10000
        );
    }

    private Task saveTask(long id) {

        Task task = createTask(id);

        repository.save(task);

        insertedIds.add(id);

        return task;
    }

    // =========================================
    // CREATE Tests
    // =========================================

    @Test
    void shouldSaveNewTask() {

        saveTask(taskId);

        assertTrue(repository.existsById(taskId));
    }

    @Test
    void shouldRejectDuplicateTaskId() {

        Task task = saveTask(taskId);

        assertThrows(
                RepositoryException.class,
                () -> repository.save(task)
        );
    }

    @Test
    void shouldRejectNullTask() {

        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void shouldRejectNonPendingTask() {

        Task task = createTask(taskId);

        task.queue();

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(task)
        );
    }

    // =========================================
    // READ Tests
    // =========================================

    @Test
    void shouldFindTaskById() {

        saveTask(taskId);

        Optional<Task> result =
                repository.findById(taskId);

        assertTrue(result.isPresent());

        Task retrieved = result.orElseThrow();

        assertEquals(taskId, retrieved.getTaskId());
        assertEquals("AI Model Training", retrieved.getTaskName());
        assertEquals(TaskPriority.HIGH, retrieved.getPriority());
        assertEquals(TaskStatus.PENDING, retrieved.getStatus());
        assertEquals(4, retrieved.getRequiredCpu());
        assertEquals(8192, retrieved.getRequiredRam());
        assertEquals(10000, retrieved.getExecutionTime());
    }

    @Test
    void shouldReturnEmptyForMissingTask() {

        Optional<Task> result =
                repository.findById(-1);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllTasks() {

        long initialCount = repository.count();

        saveTask(taskId);
        saveTask(taskId + 1);
        saveTask(taskId + 2);

        List<Task> tasks = repository.findAll();

        assertEquals(initialCount + 3, tasks.size());

        assertTrue(tasks.stream()
                .anyMatch(task -> task.getTaskId() == taskId));
    }

    @Test
    void shouldPreserveCreationTimestamp() {

        Task original = saveTask(taskId);

        Task restored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(
                original.getCreatedAt()
                        .truncatedTo(ChronoUnit.MICROS),
                restored.getCreatedAt()
        );
    }

    // =========================================
    // UPDATE Tests
    // =========================================

    @Test
    void shouldUpdateQueuedTask() {

        Task task = saveTask(taskId);

        task.queue();

        repository.update(task, sequence);

        Task restored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.QUEUED, restored.getStatus());
        assertNotNull(restored.getQueuedAt());
        assertNull(restored.getStartedAt());
    }

    @Test
    void shouldUpdateRunningTask() {

        Task task = saveTask(taskId);

        task.queue();
        repository.update(task, sequence);

        task.start();
        repository.update(task, sequence);

        Task restored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.RUNNING, restored.getStatus());
        assertNotNull(restored.getStartedAt());
        assertNull(restored.getCompletedAt());
    }

    @Test
    void shouldUpdateCompletedTask() {

        Task task = saveTask(taskId);

        task.queue();
        repository.update(task, sequence);

        task.start();
        repository.update(task, sequence);

        task.complete();
        repository.update(task, sequence);

        Task restored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.COMPLETED, restored.getStatus());

        assertNotNull(restored.getQueuedAt());
        assertNotNull(restored.getStartedAt());
        assertNotNull(restored.getCompletedAt());
    }

    @Test
    void shouldUpdateFailedTask() {

        Task task = saveTask(taskId);

        task.queue();
        repository.update(task, sequence);

        task.start();
        repository.update(task, sequence);

        task.fail();
        repository.update(task, sequence);

        Task restored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.FAILED, restored.getStatus());
        assertNotNull(restored.getCompletedAt());
    }

    @Test
    void shouldUpdateCancelledTask() {

        Task task = saveTask(taskId);

        task.cancel();

        repository.update(task, null);

        Task restored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.CANCELLED, restored.getStatus());
        assertNotNull(restored.getCompletedAt());
        assertNull(restored.getQueuedAt());
    }

    @Test
    void shouldRejectNegativeQueueSequence() {

        Task task = saveTask(taskId);

        task.queue();

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.update(task, -1L)
        );
    }

    @Test
    void shouldRejectMissingQueueSequence() {

        Task task = saveTask(taskId);

        task.queue();

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.update(task, null)
        );
    }

    @Test
    void shouldRejectUpdateOfMissingTask() {

        Task task = createTask(taskId);

        assertThrows(
                RepositoryException.class,
                () -> repository.update(task, null)
        );
    }

    // =========================================
    // DELETE Tests
    // =========================================

    @Test
    void shouldDeleteExistingTask() {

        saveTask(taskId);

        assertTrue(repository.deleteById(taskId));

        assertFalse(repository.existsById(taskId));
    }

    @Test
    void shouldReturnFalseWhenDeletingMissingTask() {

        assertFalse(repository.deleteById(-1));
    }

    // =========================================
    // Existence and Count Tests
    // =========================================

    @Test
    void shouldCheckTaskExistence() {

        saveTask(taskId);

        assertTrue(repository.existsById(taskId));
        assertFalse(repository.existsById(-1));
    }

    @Test
    void shouldCountStoredTasks() {

        long initialCount = repository.count();

        saveTask(taskId);
        saveTask(taskId + 1);

        assertEquals(initialCount + 2, repository.count());
    }

    // =========================================
    // Scheduler Recovery Tests
    // =========================================

    @Test
    void shouldRetrieveQueuedTasksInSequenceOrder() {

        Task first = saveTask(taskId);
        Task second = saveTask(taskId + 1);

        first.queue();
        second.queue();

        // Save in reverse order to verify SQL ordering
        repository.update(second, sequence + 1);
        repository.update(first, sequence);

        List<TaskRepository.QueuedTask> queuedTasks =
                repository.findQueuedTasks()
                        .stream()
                        .filter(entry ->
                                insertedIds.contains(
                                        entry.task().getTaskId()))
                        .toList();

        assertEquals(2, queuedTasks.size());

        assertEquals(
                taskId,
                queuedTasks.get(0).task().getTaskId()
        );

        assertEquals(
                taskId + 1,
                queuedTasks.get(1).task().getTaskId()
        );

        assertEquals(sequence, queuedTasks.get(0).queueSequence());
        assertEquals(sequence + 1, queuedTasks.get(1).queueSequence());
    }

    @Test
    void shouldExcludeCompletedTasksFromQueue() {

        Task task = saveTask(taskId);

        task.queue();
        task.start();
        task.complete();

        repository.update(task, sequence);

        boolean found = repository.findQueuedTasks()
                .stream()
                .anyMatch(entry ->
                        entry.task().getTaskId() == taskId);

        assertFalse(found);
    }

    @Test
    void shouldRetrieveMaximumQueueSequence() {

        long previousMaximum =
                repository.findMaxQueueSequence()
                        .orElse(-1L);

        Task task = saveTask(taskId);

        task.queue();

        repository.update(task, sequence);

        long maximum = repository.findMaxQueueSequence()
                .orElseThrow();

        assertEquals(
                Math.max(previousMaximum, sequence),
                maximum
        );
    }

    @Test
    void shouldRejectDuplicateQueueSequence() {

        Task first = saveTask(taskId);
        Task second = saveTask(taskId + 1);

        first.queue();
        second.queue();

        repository.update(first, sequence);

        assertThrows(
                RepositoryException.class,
                () -> repository.update(second, sequence)
        );
    }
}