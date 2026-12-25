package com.atharva.taskflow.resource;

import com.atharva.taskflow.model.Task;

import java.util.HashMap;
import java.util.Map;

public class ResourceManager {

    // Total system capacity
    private final int totalCpu;
    private final int totalRam;

    // Currently available resources
    private int availableCpu;
    private int availableRam;

    // Track resource allocations
    private final Map<Long, Task> allocations;

    // Constructor
    public ResourceManager(int totalCpu, int totalRam) {

        if (totalCpu <= 0 || totalRam <= 0) {
            throw new IllegalArgumentException(
                    "System resources must be positive");
        }

        this.totalCpu = totalCpu;
        this.totalRam = totalRam;

        this.availableCpu = totalCpu;
        this.availableRam = totalRam;

        this.allocations = new HashMap<>();
    }

    // Check maximum system capacity
    public boolean canEverRun(Task task) {

        validateTask(task);

        return task.getRequiredCpu() <= totalCpu
                && task.getRequiredRam() <= totalRam;
    }

    // Check current resource availability
    public boolean canAllocate(Task task) {

        validateTask(task);

        return !allocations.containsKey(task.getTaskId())
                && task.getRequiredCpu() <= availableCpu
                && task.getRequiredRam() <= availableRam;
    }

    // Allocate resources to a task
    public boolean allocate(Task task) {

        validateTask(task);

        if (!canEverRun(task)) {
            throw new IllegalArgumentException(
                    "Task exceeds maximum system capacity");
        }

        if (allocations.containsKey(task.getTaskId())) {
            throw new IllegalStateException(
                    "Resources already allocated to task: "
                            + task.getTaskId());
        }

        if (!canAllocate(task)) {
            return false;
        }

        availableCpu -= task.getRequiredCpu();
        availableRam -= task.getRequiredRam();

        allocations.put(task.getTaskId(), task);

        return true;
    }

    // Release resources after task execution
    public void release(Task task) {

        validateTask(task);

        long taskId = task.getTaskId();

        Task allocatedTask = allocations.get(taskId);

        // Check whether an allocation exists
        if (allocatedTask == null) {

            throw new IllegalStateException(
                    "No resources allocated to task: "
                            + taskId);
        }

        // Verify allocation ownership
        if (allocatedTask != task) {

            throw new IllegalStateException(
                    "Task does not own this allocation: "
                            + taskId);
        }

        // Remove allocation after successful validation
        allocations.remove(taskId);

        // Restore resources
        availableCpu += allocatedTask.getRequiredCpu();
        availableRam += allocatedTask.getRequiredRam();
    }

    // Check whether a task has allocated resources
    public boolean isAllocated(long taskId) {
        return allocations.containsKey(taskId);
    }

    // Get total allocated tasks
    public int getAllocatedTaskCount() {
        return allocations.size();
    }

    // Calculate CPU utilization percentage
    public double getCpuUtilization() {
        return ((double) (totalCpu - availableCpu)
                / totalCpu) * 100;
    }

    // Calculate RAM utilization percentage
    public double getRamUtilization() {
        return ((double) (totalRam - availableRam)
                / totalRam) * 100;
    }

    // Validate task reference
    private void validateTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null");
        }
    }

    // Getters
    public int getTotalCpu() {
        return totalCpu;
    }

    public int getTotalRam() {
        return totalRam;
    }

    public int getAvailableCpu() {
        return availableCpu;
    }

    public int getAvailableRam() {
        return availableRam;
    }

    // Resource summary
    @Override
    public String toString() {

        return String.format(
                "CPU: %d/%d available | RAM: %d/%d MB available"
                        + " | CPU Usage: %.2f%% | RAM Usage: %.2f%%",
                availableCpu,
                totalCpu,
                availableRam,
                totalRam,
                getCpuUtilization(),
                getRamUtilization());
    }
}