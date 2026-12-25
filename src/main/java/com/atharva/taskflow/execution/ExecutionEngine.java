package com.atharva.taskflow.execution;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.resource.ResourceManager;
import com.atharva.taskflow.scheduler.TaskScheduler;
import com.atharva.taskflow.service.TaskManager;

import java.util.Objects;

public class ExecutionEngine {

    private final TaskManager taskManager;
    private final TaskScheduler scheduler;
    private final ResourceManager resourceManager;

    // Constructor dependency injection
    public ExecutionEngine(
            TaskManager taskManager,
            TaskScheduler scheduler,
            ResourceManager resourceManager) {

        this.taskManager = Objects.requireNonNull(taskManager);
        this.scheduler = Objects.requireNonNull(scheduler);
        this.resourceManager = Objects.requireNonNull(resourceManager);
    }

    // Register and submit a new task
    public void submitTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null");
        }

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending tasks can be submitted");
        }

        if (!resourceManager.canEverRun(task)) {
            throw new IllegalArgumentException(
                    "Task exceeds maximum system capacity");
        }

        taskManager.registerTask(task);
        scheduler.submitTask(task);

        System.out.println(
                "[SUBMITTED] " + task.getTaskName());
    }

    // Execute the next available task
    public boolean executeNextTask() {

        Task task = scheduler.peekNextTask();

        if (task == null) {
            System.out.println("[INFO] No tasks available.");
            return false;
        }

        // Allocate resources before removing from queue
        if (!resourceManager.allocate(task)) {

            System.out.println(
                    "[WAITING] Insufficient resources for "
                            + task.getTaskName());

            return false;
        }

        try {

            scheduler.removeSelectedTask(task);

            task.start();

            System.out.println(
                    "\n[RUNNING] " + task.getTaskName());

            System.out.println(
                    "Priority: " + task.getPriority());

            System.out.println(
                    "Execution Time: "
                            + task.getExecutionTime() + " ms");

            System.out.println(resourceManager);

            // Simulate computational workload
            Thread.sleep(task.getExecutionTime());

            task.complete();

            System.out.println(
                    "[COMPLETED] " + task.getTaskName());

            return true;

        } catch (InterruptedException e) {

            task.fail();

            Thread.currentThread().interrupt();

            System.out.println(
                    "[INTERRUPTED] " + task.getTaskName());

            return false;

        } catch (RuntimeException e) {

            if (task.getStatus() == TaskStatus.RUNNING) {
                task.fail();
            }

            System.out.println(
                    "[FAILED] " + task.getTaskName());

            throw e;

        } finally {

            resourceManager.release(task);

            System.out.println(
                    "[RELEASED] Resources recovered.");

            System.out.println(resourceManager);
        }
    }

    // Execute all waiting tasks sequentially
    public void executeAllTasks() {

        System.out.println("\n================================");
        System.out.println("      EXECUTION STARTED");
        System.out.println("================================");

        while (!scheduler.isEmpty()) {

            boolean executed = executeNextTask();

            if (!executed) {
                break;
            }
        }

        System.out.println("\n================================");
        System.out.println("      EXECUTION STOPPED");
        System.out.println("================================");

        System.out.println(
                "Remaining Tasks: " + scheduler.getQueueSize());
    }
}