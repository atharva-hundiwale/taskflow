package com.atharva.taskflow.service;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.repository.TaskRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

public class TaskManager {

    // =========================================
    // In-Memory Task Registry
    // =========================================

    private final Map<Long, Task> taskRegistry;

    // =========================================
    // V2 - Persistence Layer
    // =========================================

    private final TaskRepository repository;

    private final Map<Long, Long> queueSequences;

    // =========================================
    // V1 - In-Memory Constructor
    // =========================================

    public TaskManager() {

        this.taskRegistry = new HashMap<>();
        this.queueSequences = new HashMap<>();
        this.repository = null;
    }

    // =========================================
    // V2 - Database-Backed Constructor
    // =========================================

    public TaskManager(TaskRepository repository) {

        this.taskRegistry = new HashMap<>();
        this.queueSequences = new HashMap<>();

        this.repository = Objects.requireNonNull(
                repository,
                "Task repository cannot be null"
        );

        loadTasksFromDatabase();
    }

    // =========================================
    // Restore Tasks From Database
    // =========================================

    private void loadTasksFromDatabase() {

        List<Task> storedTasks = repository.findAll();

        for (Task task : storedTasks) {

            taskRegistry.put(
                    task.getTaskId(),
                    task
            );
        }

        List<TaskRepository.QueuedTask> queuedTasks =
                repository.findQueuedTasks();

        for (TaskRepository.QueuedTask entry : queuedTasks) {

            queueSequences.put(
                    entry.task().getTaskId(),
                    entry.queueSequence()
            );
        }
    }

    // =========================================
    // Register New Task
    // =========================================

    public void registerTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null");
        }

        long taskId = task.getTaskId();

        if (taskRegistry.containsKey(taskId)) {
            throw new IllegalArgumentException(
                    "Task ID already exists: " + taskId);
        }

        // Persist before adding to memory
        if (isPersistenceEnabled()) {
            repository.save(task);
        }

        taskRegistry.put(taskId, task);
    }

    // =========================================
    // Retrieve Task By ID
    // =========================================

    public Task getTaskById(long taskId) {

        Task task = taskRegistry.get(taskId);

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task not found with ID: " + taskId);
        }

        return task;
    }

    // =========================================
    // Check Task Existence
    // =========================================

    public boolean taskExists(long taskId) {

        return taskRegistry.containsKey(taskId);
    }

    // =========================================
    // Cancel Existing Task
    // =========================================

    public void cancelTask(long taskId) {

        Task task = getTaskById(taskId);

        if (isPersistenceEnabled()
                && task.getQueuedAt() != null
                && !task.getStatus().isTerminal()
                && !queueSequences.containsKey(taskId)) {

            throw new IllegalStateException(
                    "Queue sequence unavailable for task: " + taskId);
        }

        task.cancel();

        persistTask(taskId);
    }

    // =========================================
    // V2 - Persist Task Lifecycle
    // =========================================

    public void persistTask(long taskId) {

        Task task = getTaskById(taskId);

        if (!isPersistenceEnabled()) {
            return;
        }

        Long sequence = queueSequences.get(taskId);

        if (task.getQueuedAt() != null && sequence == null) {

            throw new IllegalStateException(
                    "Queue sequence not registered for task: "
                            + taskId);
        }

        repository.update(task, sequence);
    }

    // =========================================
    // V2 - Persist Queued Task
    // =========================================

    public void persistQueuedTask(long taskId, long sequence) {

        Task task = getTaskById(taskId);

        if (task.getStatus() != TaskStatus.QUEUED) {

            throw new IllegalStateException(
                    "Task must be queued before persistence");
        }

        if (sequence < 0) {

            throw new IllegalArgumentException(
                    "Queue sequence cannot be negative");
        }

        Long existingSequence = queueSequences.get(taskId);

        if (existingSequence != null
                && existingSequence.longValue() != sequence) {

            throw new IllegalStateException(
                    "Task already has a different queue sequence");
        }

        if (isPersistenceEnabled()) {

            repository.update(task, sequence);
        }

        queueSequences.put(taskId, sequence);
    }

    // =========================================
    // V2 - Retrieve Queue Sequence
    // =========================================

    public Long getQueueSequence(long taskId) {

        getTaskById(taskId);

        return queueSequences.get(taskId);
    }

    // =========================================
    // V2 - Retrieve Next Queue Sequence
    // =========================================

    public long getNextQueueSequence() {

        if (isPersistenceEnabled()) {

            return Math.incrementExact(
                    repository.findMaxQueueSequence()
                            .orElse(-1L)
            );
        }

        long maximum = queueSequences.values()
                .stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(-1L);

        return Math.incrementExact(maximum);
    }

    // =========================================
    // V2 - Check Persistence Mode
    // =========================================

    public boolean isPersistenceEnabled() {

        return repository != null;
    }

    // =========================================
    // Retrieve All Tasks
    // =========================================

    public List<Task> getAllTasks() {

        return List.copyOf(taskRegistry.values());
    }

    // =========================================
    // Total Registered Tasks
    // =========================================

    public int getTotalTasks() {

        return taskRegistry.size();
    }

    // =========================================
    // Filter Tasks By Status
    // =========================================

    public List<Task> getTasksByStatus(TaskStatus status) {

        if (status == null) {

            throw new IllegalArgumentException(
                    "Task status cannot be null");
        }

        return taskRegistry.values()
                .stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    // =========================================
    // Filter Tasks By Priority
    // =========================================

    public List<Task> getTasksByPriority(TaskPriority priority) {

        if (priority == null) {

            throw new IllegalArgumentException(
                    "Task priority cannot be null");
        }

        return taskRegistry.values()
                .stream()
                .filter(task -> task.getPriority() == priority)
                .toList();
    }
}