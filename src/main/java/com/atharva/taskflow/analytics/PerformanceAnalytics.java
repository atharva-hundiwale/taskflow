package com.atharva.taskflow.analytics;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.service.TaskManager;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class PerformanceAnalytics {

    private final TaskManager taskManager;

    // Constructor
    public PerformanceAnalytics(TaskManager taskManager) {

        this.taskManager = Objects.requireNonNull(taskManager);
    }

    // Retrieve successfully completed tasks
    private List<Task> getCompletedTasks() {

        return taskManager.getTasksByStatus(
                TaskStatus.COMPLETED);
    }

    // Calculate individual waiting time
    public long getWaitingTime(Task task) {

        Objects.requireNonNull(task);

        if (task.getQueuedAt() == null
                || task.getStartedAt() == null) {

            throw new IllegalStateException(
                    "Task has not started execution");
        }

        return Duration.between(
                task.getQueuedAt(),
                task.getStartedAt()
        ).toMillis();
    }

    // Calculate actual execution duration
    public long getActualExecutionTime(Task task) {

        Objects.requireNonNull(task);

        if (task.getStartedAt() == null
                || task.getCompletedAt() == null) {

            throw new IllegalStateException(
                    "Task execution duration is unavailable");
        }

        return Duration.between(
                task.getStartedAt(),
                task.getCompletedAt()
        ).toMillis();
    }

    // Calculate turnaround time
    public long getTurnaroundTime(Task task) {

        Objects.requireNonNull(task);

        if (task.getQueuedAt() == null
                || task.getCompletedAt() == null) {

            throw new IllegalStateException(
                    "Task turnaround time is unavailable");
        }

        return Duration.between(
                task.getQueuedAt(),
                task.getCompletedAt()
        ).toMillis();
    }

    // Average waiting time
    public double getAverageWaitingTime() {

        return getCompletedTasks()
                .stream()
                .mapToLong(this::getWaitingTime)
                .average()
                .orElse(0.0);
    }

    // Average execution time
    public double getAverageExecutionTime() {

        return getCompletedTasks()
                .stream()
                .mapToLong(this::getActualExecutionTime)
                .average()
                .orElse(0.0);
    }

    // Average turnaround time
    public double getAverageTurnaroundTime() {

        return getCompletedTasks()
                .stream()
                .mapToLong(this::getTurnaroundTime)
                .average()
                .orElse(0.0);
    }

    // Maximum waiting time
    public long getMaximumWaitingTime() {

        return getCompletedTasks()
                .stream()
                .mapToLong(this::getWaitingTime)
                .max()
                .orElse(0L);
    }

    // Minimum waiting time
    public long getMinimumWaitingTime() {

        return getCompletedTasks()
                .stream()
                .mapToLong(this::getWaitingTime)
                .min()
                .orElse(0L);
    }

    // Percentage of registered tasks completed
    public double getCompletionRate() {

        int totalTasks = taskManager.getTotalTasks();

        if (totalTasks == 0) {
            return 0.0;
        }

        int completedTasks = getCompletedTasks().size();

        return ((double) completedTasks / totalTasks)
                * 100;
    }

    // Percentage of registered tasks that failed
    public double getFailureRate() {

        int totalTasks = taskManager.getTotalTasks();

        if (totalTasks == 0) {
            return 0.0;
        }

        int failedTasks = taskManager
                .getTasksByStatus(TaskStatus.FAILED)
                .size();

        return ((double) failedTasks / totalTasks)
                * 100;
    }

    // Completed tasks per second
    public double getThroughput() {

        List<Task> completedTasks = getCompletedTasks();

        if (completedTasks.isEmpty()) {
            return 0.0;
        }

        Instant firstSubmission = completedTasks.stream()
                .map(Task::getQueuedAt)
                .min(Instant::compareTo)
                .orElseThrow();

        Instant lastCompletion = completedTasks.stream()
                .map(Task::getCompletedAt)
                .max(Instant::compareTo)
                .orElseThrow();

        double totalSeconds = Duration.between(
                firstSubmission,
                lastCompletion
        ).toMillis() / 1000.0;

        if (totalSeconds <= 0) {
            return 0.0;
        }

        return completedTasks.size() / totalSeconds;
    }

    // Display performance report
    public void displayPerformanceReport() {

        System.out.println();
        System.out.println("================================================");
        System.out.println("           TASKFLOW PERFORMANCE REPORT");
        System.out.println("================================================");

        System.out.println("Total Tasks          : "
                + taskManager.getTotalTasks());

        System.out.println("Completed Tasks      : "
                + getCompletedTasks().size());

        System.out.println("Failed Tasks         : "
                + taskManager.getTasksByStatus(
                        TaskStatus.FAILED).size());

        System.out.println("Cancelled Tasks      : "
                + taskManager.getTasksByStatus(
                        TaskStatus.CANCELLED).size());

        System.out.println("------------------------------------------------");

        System.out.printf(
                "Completion Rate      : %.2f%%%n",
                getCompletionRate());

        System.out.printf(
                "Failure Rate         : %.2f%%%n",
                getFailureRate());

        if (getCompletedTasks().isEmpty()) {

            System.out.println(
                    "Timing metrics       : No completed tasks");

        } else {

            System.out.println(
                    "------------------------------------------------");

            System.out.printf(
                    "Avg Waiting Time     : %.2f ms%n",
                    getAverageWaitingTime());

            System.out.printf(
                    "Avg Execution Time   : %.2f ms%n",
                    getAverageExecutionTime());

            System.out.printf(
                    "Avg Turnaround Time  : %.2f ms%n",
                    getAverageTurnaroundTime());

            System.out.println(
                    "Max Waiting Time     : "
                            + getMaximumWaitingTime() + " ms");

            System.out.println(
                    "Min Waiting Time     : "
                            + getMinimumWaitingTime() + " ms");

            System.out.printf(
                    "Throughput           : %.4f tasks/sec%n",
                    getThroughput());
        }

        System.out.println("================================================");
    }
}