package com.atharva.taskflow.repository;

import com.atharva.taskflow.config.DatabaseConnection;
import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JdbcTaskRepository implements TaskRepository {

    // =========================================
    // SQL Queries
    // =========================================

    private static final String INSERT_TASK = """
            INSERT INTO tasks (
                task_id,
                task_name,
                priority,
                status,
                queue_sequence,
                required_cpu,
                required_ram,
                execution_time_ms,
                created_at,
                queued_at,
                started_at,
                completed_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String FIND_BY_ID = """
            SELECT *
            FROM tasks
            WHERE task_id = ?
            """;

    private static final String FIND_ALL = """
            SELECT *
            FROM tasks
            ORDER BY task_id
            """;

    private static final String UPDATE_TASK = """
            UPDATE tasks
            SET status = ?,
                queue_sequence = ?,
                queued_at = ?,
                started_at = ?,
                completed_at = ?
            WHERE task_id = ?
            """;

    private static final String DELETE_BY_ID = """
            DELETE FROM tasks
            WHERE task_id = ?
            """;

    private static final String EXISTS_BY_ID = """
            SELECT 1
            FROM tasks
            WHERE task_id = ?
            """;

    private static final String COUNT_TASKS = """
            SELECT COUNT(*)
            FROM tasks
            """;

    private static final String FIND_QUEUED_TASKS = """
            SELECT *
            FROM tasks
            WHERE status = 'QUEUED'
            ORDER BY queue_sequence
            """;

    private static final String FIND_MAX_QUEUE_SEQUENCE = """
            SELECT MAX(queue_sequence)
            FROM tasks
            """;

    // =========================================
    // CREATE - Save New Task
    // =========================================

    @Override
    public void save(Task task) {

        Objects.requireNonNull(task, "Task cannot be null");

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only new pending tasks can be saved");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(INSERT_TASK)) {

            statement.setLong(1, task.getTaskId());
            statement.setString(2, task.getTaskName());
            statement.setString(3, task.getPriority().name());
            statement.setString(4, task.getStatus().name());

            statement.setNull(5, Types.BIGINT);

            statement.setInt(6, task.getRequiredCpu());
            statement.setInt(7, task.getRequiredRam());
            statement.setLong(8, task.getExecutionTime());

            setInstant(statement, 9, task.getCreatedAt());
            setInstant(statement, 10, task.getQueuedAt());
            setInstant(statement, 11, task.getStartedAt());
            setInstant(statement, 12, task.getCompletedAt());

            int affectedRows = statement.executeUpdate();

            if (affectedRows != 1) {
                throw new RepositoryException(
                        "Task insertion failed: " + task.getTaskId());
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to save task: " + task.getTaskId(), e);
        }
    }

    // =========================================
    // READ - Find Task By ID
    // =========================================

    @Override
    public Optional<Task> findById(long taskId) {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setLong(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRowToTask(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to retrieve task: " + taskId, e);
        }
    }

    // =========================================
    // READ - Find All Tasks
    // =========================================

    @Override
    public List<Task> findAll() {

        List<Task> tasks = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);

             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {
                tasks.add(mapRowToTask(resultSet));
            }

            return tasks;

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to retrieve all tasks", e);
        }
    }

    // =========================================
    // UPDATE - Task Lifecycle
    // =========================================

    @Override
    public void update(Task task, Long queueSequence) {

        Objects.requireNonNull(task, "Task cannot be null");

        if (queueSequence != null && queueSequence < 0) {
            throw new IllegalArgumentException(
                    "Queue sequence cannot be negative");
        }

        if ((task.getQueuedAt() == null)
                != (queueSequence == null)) {

            throw new IllegalArgumentException(
                    "Queue sequence and queue timestamp must match");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_TASK)) {

            statement.setString(1, task.getStatus().name());

            if (queueSequence == null) {
                statement.setNull(2, Types.BIGINT);
            } else {
                statement.setLong(2, queueSequence);
            }

            setInstant(statement, 3, task.getQueuedAt());
            setInstant(statement, 4, task.getStartedAt());
            setInstant(statement, 5, task.getCompletedAt());

            statement.setLong(6, task.getTaskId());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new RepositoryException(
                        "Task not found: " + task.getTaskId());
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to update task: " + task.getTaskId(), e);
        }
    }

    // =========================================
    // DELETE - Remove Task
    // =========================================

    @Override
    public boolean deleteById(long taskId) {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(DELETE_BY_ID)) {

            statement.setLong(1, taskId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to delete task: " + taskId, e);
        }
    }

    // =========================================
    // Check Task Existence
    // =========================================

    @Override
    public boolean existsById(long taskId) {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(EXISTS_BY_ID)) {

            statement.setLong(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to check task existence: " + taskId, e);
        }
    }

    // =========================================
    // Count Stored Tasks
    // =========================================

    @Override
    public long count() {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(COUNT_TASKS);

             ResultSet resultSet =
                     statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getLong(1);
            }

            throw new RepositoryException(
                    "Task count query returned no result");

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to count tasks", e);
        }
    }

    // =========================================
    // Retrieve Queued Tasks for Recovery
    // =========================================

    @Override
    public List<QueuedTask> findQueuedTasks() {

        List<QueuedTask> queuedTasks = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(FIND_QUEUED_TASKS);

             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {

                Task task = mapRowToTask(resultSet);

                long sequence =
                        resultSet.getLong("queue_sequence");

                queuedTasks.add(
                        new QueuedTask(task, sequence)
                );
            }

            return queuedTasks;

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to retrieve queued tasks", e);
        }
    }

    // =========================================
    // Retrieve Maximum Queue Sequence
    // =========================================

    @Override
    public Optional<Long> findMaxQueueSequence() {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             FIND_MAX_QUEUE_SEQUENCE);

             ResultSet resultSet =
                     statement.executeQuery()) {

            if (resultSet.next()) {

                Long sequence =
                        resultSet.getObject(1, Long.class);

                return Optional.ofNullable(sequence);
            }

            return Optional.empty();

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Failed to retrieve maximum queue sequence", e);
        }
    }

    // =========================================
    // Database Row to Java Task Mapping
    // =========================================

    private Task mapRowToTask(ResultSet resultSet)
            throws SQLException {

        try {

            return Task.restore(
                    resultSet.getLong("task_id"),

                    resultSet.getString("task_name"),

                    TaskPriority.valueOf(
                            resultSet.getString("priority")),

                    TaskStatus.valueOf(
                            resultSet.getString("status")),

                    resultSet.getInt("required_cpu"),

                    resultSet.getInt("required_ram"),

                    resultSet.getLong("execution_time_ms"),

                    getInstant(resultSet, "created_at"),

                    getInstant(resultSet, "queued_at"),

                    getInstant(resultSet, "started_at"),

                    getInstant(resultSet, "completed_at")
            );

        } catch (IllegalArgumentException e) {

            throw new RepositoryException(
                    "Invalid stored task data for task ID: "
                            + resultSet.getLong("task_id"), e);
        }
    }

    // =========================================
    // Java Instant to MySQL DATETIME
    // =========================================

    private void setInstant(
            PreparedStatement statement,
            int parameterIndex,
            Instant instant) throws SQLException {

        if (instant == null) {

            statement.setNull(
                    parameterIndex,
                    Types.TIMESTAMP
            );

        } else {

            LocalDateTime dateTime =
                    LocalDateTime.ofInstant(
                            instant.truncatedTo(
                                    java.time.temporal.ChronoUnit.MICROS),
                            ZoneOffset.UTC
                    );

            statement.setObject(parameterIndex, dateTime);
        }
    }

    // =========================================
    // MySQL DATETIME to Java Instant
    // =========================================

    private Instant getInstant(
            ResultSet resultSet,
            String columnName) throws SQLException {

        LocalDateTime dateTime =
                resultSet.getObject(
                        columnName,
                        LocalDateTime.class
                );

        if (dateTime == null) {
            return null;
        }

        return dateTime.toInstant(ZoneOffset.UTC);
    }
}