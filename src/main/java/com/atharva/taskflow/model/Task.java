package com.atharva.taskflow.model;

import java.time.Instant;

public class Task {

    // Task identification
    private final long taskId;
    private final String taskName;

    // Scheduling properties
    private final TaskPriority priority;
    private TaskStatus status;

    // Resource requirements
    private final int requiredCpu;
    private final int requiredRam;
    private final long executionTime;

    // Lifecycle timestamps
    private final Instant createdAt;
    private Instant queuedAt;
    private Instant startedAt;
    private Instant completedAt;

    public Task(long taskId, String taskName,
            TaskPriority priority, int requiredCpu,
            int requiredRam, long executionTime) {

        // Input validation
        if (taskId <= 0) {
            throw new IllegalArgumentException(
                    "Task ID must be positive");
        }

        if (taskName == null || taskName.isBlank()) {
            throw new IllegalArgumentException(
                    "Task name cannot be empty");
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

        // Initialize task properties
        this.taskId = taskId;
        this.taskName = taskName.strip();
        this.priority = priority;
        this.requiredCpu = requiredCpu;
        this.requiredRam = requiredRam;
        this.executionTime = executionTime;

        // Initialize lifecycle
        this.status = TaskStatus.PENDING;
        this.createdAt = Instant.now();
        this.queuedAt = null;
        this.startedAt = null;
        this.completedAt = null;
    }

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

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getQueuedAt() {
        return queuedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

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