package com.atharva.taskflow.service;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.model.TaskPriority;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class TaskManager {

    private final Map<Long, Task> taskRegistry;

    public TaskManager() {
        this.taskRegistry = new HashMap<>();
    }

    // Register a new task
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

        taskRegistry.put(taskId, task);
    }

    // Retrieve a task using its ID
    public Task getTaskById(long taskId) {

        Task task = taskRegistry.get(taskId);

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task not found with ID: " + taskId);
        }

        return task;
    }

    // Check whether a task exists
    public boolean taskExists(long taskId) {
        return taskRegistry.containsKey(taskId);
    }

    // Cancel an existing task
    public void cancelTask(long taskId) {

        Task task = getTaskById(taskId);

        task.cancel();
    }

    // Retrieve all registered tasks
    public List<Task> getAllTasks() {
        return List.copyOf(taskRegistry.values());
    }

    // Return total number of registered tasks
    public int getTotalTasks() {
        return taskRegistry.size();
    }

    // Filter tasks by status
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

    // Filter tasks by priority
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