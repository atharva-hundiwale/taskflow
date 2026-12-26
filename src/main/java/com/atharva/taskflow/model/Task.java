package com.atharva.taskflow.model;

import java.time.Instant;

public class Task {

    // =========================================
    // Task identification
    // =========================================

    private final long taskId;
    private final String taskName;

    // =========================================
    // Scheduling properties
    // =========================================

    private final TaskPriority priority;
    private TaskStatus status;

    // =========================================
    // Resource requirements
    // =========================================

    private final int requiredCpu;
    private final int requiredRam;
    private final long executionTime;

    // =========================================
    // Lifecycle timestamps
    // =========================================

    private final Instant createdAt;
    private Instant queuedAt;
    private Instant startedAt;
    private Instant completedAt;

    // =========================================
    // Public Constructor - Create New Task
    // =========================================

    public Task(long taskId, String taskName,
            TaskPriority priority, int requiredCpu,
            int requiredRam, long executionTime) {

        this(taskId, taskName, priority,
                requiredCpu, requiredRam,
                executionTime, Instant.now());
    }

    // =========================================
    // Private Constructor - Shared Initialization
    // =========================================

    private Task(long taskId, String taskName,
            TaskPriority priority, int requiredCpu,
            int requiredRam, long executionTime,
            Instant createdAt) {

        // Input validation
        if (taskId <= 0) {
            throw new IllegalArgumentException(
                    "Task ID must be positive");
        }

        if (taskName == null || taskName.isBlank()) {
            throw new IllegalArgumentException(
                    "Task name cannot be empty");
        }

        String normalizedName = taskName.strip();

        if (normalizedName.codePointCount(
                0, normalizedName.length()) > 255) {
            throw new IllegalArgumentException(
                    "Task name cannot exceed 255 characters");
        }

        if (priority == null) {
            throw new IllegalArgumentException(
                    "Task priority is required");
        }

        if (requiredCpu <= 0) {
            throw new IllegalArgumentException(
                    "CPU requirement must be positive");
        }

        if (requiredRam <= 0) {
            throw new IllegalArgumentException(
                    "RAM requirement must be positive");
        }

        if (executionTime <= 0) {
            throw new IllegalArgumentException(
                    "Execution time must be positive");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException(
                    "Creation timestamp is required");
        }

        // Initialize task properties
        this.taskId = taskId;
        this.taskName = normalizedName;
        this.priority = priority;
        this.requiredCpu = requiredCpu;
        this.requiredRam = requiredRam;
        this.executionTime = executionTime;

        // Initialize lifecycle
        this.status = TaskStatus.PENDING;
        this.createdAt = createdAt;
        this.queuedAt = null;
        this.startedAt = null;
        this.completedAt = null;
    }

    // =========================================
    // V2 - Task Restoration
    // =========================================

    public static Task restore(
            long taskId,
            String taskName,
            TaskPriority priority,
            TaskStatus status,
            int requiredCpu,
            int requiredRam,
            long executionTime,
            Instant createdAt,
            Instant queuedAt,
            Instant startedAt,
            Instant completedAt) {

        // Validate task status
        if (status == null) {
            throw new IllegalArgumentException(
                    "Task status is required");
        }

        // Create task using shared initialization
        Task task = new Task(
                taskId,
                taskName,
                priority,
                requiredCpu,
                requiredRam,
                executionTime,
                createdAt
        );

        // Validate lifecycle consistency
        boolean validLifecycle = switch (status) {

            case PENDING ->
                    queuedAt == null
                    && startedAt == null
                    && completedAt == null;

            case QUEUED ->
                    queuedAt != null
                    && startedAt == null
                    && completedAt == null;

            case RUNNING ->
                    queuedAt != null
                    && startedAt != null
                    && completedAt == null;

            case COMPLETED, FAILED ->
                    queuedAt != null
                    && startedAt != null
                    && completedAt != null;

            case CANCELLED ->
                    completedAt != null
                    && (startedAt == null || queuedAt != null);
        };

        if (!validLifecycle) {
            throw new IllegalArgumentException(
                    "Invalid lifecycle for status: " + status);
        }

        // Validate queue timestamp
        if (queuedAt != null
                && queuedAt.isBefore(createdAt)) {

            throw new IllegalArgumentException(
                    "Queue time cannot precede creation time");
        }

        // Validate execution start timestamp
        if (startedAt != null
                && startedAt.isBefore(queuedAt)) {

            throw new IllegalArgumentException(
                    "Start time cannot precede queue time");
        }

        // Determine the latest lifecycle event
        Instant lastEvent = createdAt;

        if (queuedAt != null) {
            lastEvent = queuedAt;
        }

        if (startedAt != null) {
            lastEvent = startedAt;
        }

        // Validate completion timestamp
        if (completedAt != null
                && completedAt.isBefore(lastEvent)) {

            throw new IllegalArgumentException(
                    "Completion time cannot precede previous events");
        }

        // Restore persisted lifecycle information
        task.status = status;
        task.queuedAt = queuedAt;
        task.startedAt = startedAt;
        task.completedAt = completedAt;

        return task;
    }

    // =========================================
    // Task Lifecycle Management
    // =========================================

    // Move task into scheduling queue
    public void queue() {

        if (status != TaskStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending tasks can be queued");
        }

        this.status = TaskStatus.QUEUED;
        this.queuedAt = Instant.now();
    }

    // Start task execution
    public void start() {

        if (status != TaskStatus.QUEUED) {
            throw new IllegalStateException(
                    "Only queued tasks can be started");
        }

        this.status = TaskStatus.RUNNING;
        this.startedAt = Instant.now();
    }

    // Mark task as completed
    public void complete() {

        if (status != TaskStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only running tasks can be completed");
        }

        this.status = TaskStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    // Mark task as failed
    public void fail() {

        if (status != TaskStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only running tasks can fail");
        }

        this.status = TaskStatus.FAILED;
        this.completedAt = Instant.now();
    }

    // Cancel task
    public void cancel() {

        if (status.isTerminal()) {
            throw new IllegalStateException(
                    "Cannot cancel a terminal task");
        }

        this.status = TaskStatus.CANCELLED;
        this.completedAt = Instant.now();
    }

    // =========================================
    // Getters
    // =========================================

    public long getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public int getRequiredCpu() {
        return requiredCpu;
    }

    public int getRequiredRam() {
        return requiredRam;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getQueuedAt() {
        return queuedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    // =========================================
    // String Representation
    // =========================================

    @Override
    public String toString() {
        return "Task{" +
                "taskId=" + taskId +
                ", taskName='" + taskName + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", requiredCpu=" + requiredCpu +
                ", requiredRam=" + requiredRam + " MB" +
                ", executionTime=" + executionTime + " ms" +
                '}';
    }
}