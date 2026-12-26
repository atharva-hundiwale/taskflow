package com.atharva.taskflow.service;

import com.atharva.taskflow.config.DatabaseConnection;
import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.repository.JdbcTaskRepository;
import com.atharva.taskflow.repository.TaskRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.temporal.ChronoUnit;

import java.util.ArrayList;
import java.util.List;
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
class TaskManagerPersistenceTest {

    private TaskRepository repository;
    private TaskManager taskManager;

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

        taskManager = new TaskManager(repository);

        taskId = ThreadLocalRandom.current()
                .nextLong(1, Long.MAX_VALUE - 10);

        sequence = taskManager.getNextQueueSequence();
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

    private Task registerTask(long id) {

        Task task = createTask(id);

        taskManager.registerTask(task);

        insertedIds.add(id);

        return task;
    }

    // =========================================
    // Persistence Configuration Tests
    // =========================================

    @Test
    void shouldEnablePersistence() {

        assertTrue(taskManager.isPersistenceEnabled());
    }

    @Test
    void shouldSupportInMemoryMode() {

        TaskManager memoryManager = new TaskManager();

        assertFalse(memoryManager.isPersistenceEnabled());
    }

    @Test
    void shouldRejectNullRepository() {

        assertThrows(
                NullPointerException.class,
                () -> new TaskManager(null)
        );
    }

    // =========================================
    // Registration Tests
    // =========================================

    @Test
    void shouldPersistRegisteredTask() {

        registerTask(taskId);

        assertTrue(taskManager.taskExists(taskId));

        assertTrue(repository.existsById(taskId));

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(taskId, stored.getTaskId());
        assertEquals("AI Model Training", stored.getTaskName());
        assertEquals(TaskStatus.PENDING, stored.getStatus());
    }

    @Test
    void shouldRejectDuplicateRegistration() {

        registerTask(taskId);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskManager.registerTask(
                        createTask(taskId))
        );
    }

    @Test
    void shouldPersistMultipleTasks() {

        long initialCount = repository.count();

        registerTask(taskId);
        registerTask(taskId + 1);
        registerTask(taskId + 2);

        assertEquals(initialCount + 3, repository.count());

        assertEquals(
                initialCount + 3,
                taskManager.getTotalTasks()
        );
    }

    // =========================================
    // Lifecycle Persistence Tests
    // =========================================

    @Test
    void shouldPersistQueuedTask() {

        Task task = registerTask(taskId);

        task.queue();

        taskManager.persistQueuedTask(taskId, sequence);

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.QUEUED, stored.getStatus());
        assertNotNull(stored.getQueuedAt());

        assertEquals(
                Long.valueOf(sequence),
                taskManager.getQueueSequence(taskId)
        );
    }

    @Test
    void shouldPersistRunningTask() {

        Task task = registerTask(taskId);

        task.queue();
        taskManager.persistQueuedTask(taskId, sequence);

        task.start();
        taskManager.persistTask(taskId);

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.RUNNING, stored.getStatus());
        assertNotNull(stored.getStartedAt());
    }

    @Test
    void shouldPersistCompletedTask() {

        Task task = registerTask(taskId);

        task.queue();
        taskManager.persistQueuedTask(taskId, sequence);

        task.start();
        taskManager.persistTask(taskId);

        task.complete();
        taskManager.persistTask(taskId);

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.COMPLETED, stored.getStatus());
        assertNotNull(stored.getCompletedAt());
    }

    @Test
    void shouldPersistFailedTask() {

        Task task = registerTask(taskId);

        task.queue();
        taskManager.persistQueuedTask(taskId, sequence);

        task.start();
        taskManager.persistTask(taskId);

        task.fail();
        taskManager.persistTask(taskId);

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.FAILED, stored.getStatus());
        assertNotNull(stored.getCompletedAt());
    }

    @Test
    void shouldPersistPendingTaskCancellation() {

        registerTask(taskId);

        taskManager.cancelTask(taskId);

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.CANCELLED, stored.getStatus());
        assertNotNull(stored.getCompletedAt());
        assertNull(stored.getQueuedAt());
    }

    @Test
    void shouldPersistQueuedTaskCancellation() {

        Task task = registerTask(taskId);

        task.queue();

        taskManager.persistQueuedTask(taskId, sequence);

        taskManager.cancelTask(taskId);

        Task stored = repository.findById(taskId)
                .orElseThrow();

        assertEquals(TaskStatus.CANCELLED, stored.getStatus());
        assertNotNull(stored.getQueuedAt());
        assertNotNull(stored.getCompletedAt());
    }

    // =========================================
    // Application Restart Simulation
    // =========================================

    @Test
    void shouldRestoreTasksAfterRestart() {

        registerTask(taskId);
        registerTask(taskId + 1);

        TaskManager restartedManager =
                new TaskManager(new JdbcTaskRepository());

        assertTrue(restartedManager.taskExists(taskId));

        assertTrue(restartedManager.taskExists(taskId + 1));

        assertEquals(
                taskManager.getTotalTasks(),
                restartedManager.getTotalTasks()
        );
    }

    @Test
    void shouldRestoreCompletedTaskAfterRestart() {

        Task task = registerTask(taskId);

        task.queue();
        taskManager.persistQueuedTask(taskId, sequence);

        task.start();
        taskManager.persistTask(taskId);

        task.complete();
        taskManager.persistTask(taskId);

        TaskManager restartedManager =
                new TaskManager(new JdbcTaskRepository());

        Task restored = restartedManager.getTaskById(taskId);

        assertEquals(TaskStatus.COMPLETED, restored.getStatus());

        assertEquals(
                task.getCompletedAt()
                        .truncatedTo(ChronoUnit.MICROS),
                restored.getCompletedAt()
        );
    }

    @Test
    void shouldRestoreQueuedTaskAfterRestart() {

        Task task = registerTask(taskId);

        task.queue();

        taskManager.persistQueuedTask(taskId, sequence);

        TaskManager restartedManager =
                new TaskManager(new JdbcTaskRepository());

        Task restored = restartedManager.getTaskById(taskId);

        assertEquals(TaskStatus.QUEUED, restored.getStatus());

        assertEquals(
                Long.valueOf(sequence),
                restartedManager.getQueueSequence(taskId)
        );
    }

    @Test
    void shouldPreserveQueueSequenceAfterRestart() {

        Task task = registerTask(taskId);

        task.queue();

        taskManager.persistQueuedTask(taskId, sequence);

        TaskManager restartedManager =
                new TaskManager(new JdbcTaskRepository());

        assertEquals(
                sequence + 1,
                restartedManager.getNextQueueSequence()
        );
    }

    @Test
    void shouldPreserveCreationTimeAfterRestart() {

        Task original = registerTask(taskId);

        TaskManager restartedManager =
                new TaskManager(new JdbcTaskRepository());

        Task restored = restartedManager.getTaskById(taskId);

        assertEquals(
                original.getCreatedAt()
                        .truncatedTo(ChronoUnit.MICROS),
                restored.getCreatedAt()
        );
    }

    @Test
    void shouldPreventDuplicateRegistrationAfterRestart() {

        registerTask(taskId);

        TaskManager restartedManager =
                new TaskManager(new JdbcTaskRepository());

        assertThrows(
                IllegalArgumentException.class,
                () -> restartedManager.registerTask(
                        createTask(taskId))
        );
    }

    // =========================================
    // Invalid Operation Tests
    // =========================================

    @Test
    void shouldRejectNegativeQueueSequence() {

        Task task = registerTask(taskId);

        task.queue();

        assertThrows(
                IllegalArgumentException.class,
                () -> taskManager.persistQueuedTask(taskId, -1)
        );
    }

    @Test
    void shouldRejectQueuePersistenceForPendingTask() {

        registerTask(taskId);

        assertThrows(
                IllegalStateException.class,
                () -> taskManager.persistQueuedTask(
                        taskId, sequence)
        );
    }

    @Test
    void shouldRejectMissingQueueSequence() {

        Task task = registerTask(taskId);

        task.queue();

        assertThrows(
                IllegalStateException.class,
                () -> taskManager.persistTask(taskId)
        );
    }

    @Test
    void shouldRejectChangedQueueSequence() {

        Task task = registerTask(taskId);

        task.queue();

        taskManager.persistQueuedTask(taskId, sequence);

        assertThrows(
                IllegalStateException.class,
                () -> taskManager.persistQueuedTask(
                        taskId, sequence + 1)
        );
    }
}