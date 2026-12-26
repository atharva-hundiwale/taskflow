package com.atharva.taskflow.repository;

import com.atharva.taskflow.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    // Store a newly created pending task
    void save(Task task);

    // Retrieve a task by its ID
    Optional<Task> findById(long taskId);

    // Retrieve all tasks
    List<Task> findAll();

    // Update task lifecycle and scheduling information
    void update(Task task, Long queueSequence);

    // Delete a task
    boolean deleteById(long taskId);

    // Check whether a task exists
    boolean existsById(long taskId);

    // Count all stored tasks
    long count();

    // Retrieve queued tasks in submission order
    List<QueuedTask> findQueuedTasks();

    // Retrieve the highest stored sequence
    Optional<Long> findMaxQueueSequence();

    // Preserve scheduling metadata during recovery
    record QueuedTask(Task task, long queueSequence) {
    }
}