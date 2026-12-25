package com.atharva.taskflow.scheduler;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.PriorityQueue;
import java.util.concurrent.TimeUnit;

public class TaskScheduler {

    // Separate FIFO queue for each priority
    private final EnumMap<TaskPriority,
            ArrayDeque<ScheduledTask>> queues;

    private final AgingPolicy agingPolicy;

    private long sequenceCounter = 0;

    // Preserve the selected task during resource allocation
    private ScheduledTask selectedEntry;

    // Scheduling metadata
    private record ScheduledTask(
            Task task,
            long sequence,
            long queuedAt) {
    }

    // Dashboard information
    private record QueueEntry(
            ScheduledTask entry,
            int effectivePriority,
            long waitingSeconds) {
    }

    // Default aging interval: 10 seconds
    public TaskScheduler() {
        this(10000);
    }

    // Configurable aging interval
    public TaskScheduler(long agingIntervalMs) {

        this.agingPolicy = new AgingPolicy(agingIntervalMs);

        this.queues = new EnumMap<>(TaskPriority.class);

        for (TaskPriority priority : TaskPriority.values()) {
            queues.put(priority, new ArrayDeque<>());
        }
    }

    // Submit a new task
    public void submitTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null");
        }

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending tasks can be submitted");
        }

        task.queue();

        ScheduledTask entry = new ScheduledTask(
                task,
                sequenceCounter++,
                System.nanoTime());

        queues.get(task.getPriority()).offerLast(entry);

        selectedEntry = null;
    }

    // Remove cancelled or invalid tasks from queue head
    private void cleanQueue(
            ArrayDeque<ScheduledTask> queue) {

        while (!queue.isEmpty()
                && queue.peekFirst().task().getStatus()
                != TaskStatus.QUEUED) {

            queue.pollFirst();
        }
    }

    // Calculate effective priority dynamically
    private int getEffectivePriority(
            ScheduledTask entry,
            long currentTime) {

        long waitingTimeMs =
                TimeUnit.NANOSECONDS.toMillis(
                        currentTime - entry.queuedAt());

        return agingPolicy.calculateEffectivePriority(
                entry.task().getPriority(),
                waitingTimeMs);
    }

    // Select the best task from queue heads
    private ScheduledTask findBestTask() {

        ScheduledTask bestTask = null;

        int highestPriority = -1;

        long currentTime = System.nanoTime();

        for (ArrayDeque<ScheduledTask> queue
                : queues.values()) {

            cleanQueue(queue);

            if (queue.isEmpty()) {
                continue;
            }

            ScheduledTask candidate = queue.peekFirst();

            int effectivePriority = getEffectivePriority(
                    candidate, currentTime);

            // Higher effective priority wins
            // Earlier submission wins a tie
            if (bestTask == null
                    || effectivePriority > highestPriority
                    || (effectivePriority == highestPriority
                    && candidate.sequence()
                    < bestTask.sequence())) {

                bestTask = candidate;
                highestPriority = effectivePriority;
            }
        }

        return bestTask;
    }

    // View next scheduled task
    public Task peekNextTask() {

        selectedEntry = findBestTask();

        return selectedEntry == null
                ? null
                : selectedEntry.task();
    }

    // Retrieve and remove next scheduled task
    public Task getNextTask() {

        Task task = peekNextTask();

        if (task != null) {
            removeSelectedTask(task);
        }

        return task;
    }

    // Remove the exact task selected for allocation
    public void removeSelectedTask(Task selectedTask) {

        if (selectedEntry == null
                || selectedEntry.task() != selectedTask
                || selectedTask.getStatus()
                != TaskStatus.QUEUED) {

            throw new IllegalStateException(
                    "Invalid task selection");
        }

        ArrayDeque<ScheduledTask> queue =
                queues.get(selectedTask.getPriority());

        if (queue.peekFirst() != selectedEntry) {
            throw new IllegalStateException(
                    "Selected task is no longer at queue head");
        }

        queue.pollFirst();

        selectedEntry = null;
    }

    // Count valid waiting tasks
    public int getQueueSize() {

        int count = 0;

        for (ArrayDeque<ScheduledTask> queue
                : queues.values()) {

            for (ScheduledTask entry : queue) {

                if (entry.task().getStatus()
                        == TaskStatus.QUEUED) {
                    count++;
                }
            }
        }

        return count;
    }

    // Check whether all queues are empty
    public boolean isEmpty() {

        for (ArrayDeque<ScheduledTask> queue
                : queues.values()) {

            cleanQueue(queue);

            if (!queue.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    // Display scheduling queue and aging information
    public void displayQueueDetails() {

        long currentTime = System.nanoTime();

        // Temporary sorted snapshot for display
        PriorityQueue<QueueEntry> snapshot =
                new PriorityQueue<>(
                        Comparator.comparingInt(
                                QueueEntry::effectivePriority)
                                .reversed()
                                .thenComparingLong(
                                        item -> item.entry()
                                                .sequence()));

        for (ArrayDeque<ScheduledTask> queue
                : queues.values()) {

            for (ScheduledTask entry : queue) {

                if (entry.task().getStatus()
                        != TaskStatus.QUEUED) {
                    continue;
                }

                int effectivePriority =
                        getEffectivePriority(
                                entry, currentTime);

                long waitingSeconds =
                        TimeUnit.NANOSECONDS.toSeconds(
                                currentTime - entry.queuedAt());

                snapshot.offer(new QueueEntry(
                        entry,
                        effectivePriority,
                        waitingSeconds));
            }
        }

        if (snapshot.isEmpty()) {
            System.out.println(
                    "Scheduling queue is empty.");
            return;
        }

        System.out.println("\n--- SCHEDULING QUEUE ---");

        System.out.printf(
                "%-6s %-24s %-12s %-12s %-12s%n",
                "ID", "TASK", "ORIGINAL",
                "EFFECTIVE", "WAIT (SEC)");

        while (!snapshot.isEmpty()) {

            QueueEntry item = snapshot.poll();

            Task task = item.entry().task();

            System.out.printf(
                    "%-6d %-24s %-12s %-12d %-12d%n",
                    task.getTaskId(),
                    task.getTaskName(),
                    task.getPriority(),
                    item.effectivePriority(),
                    item.waitingSeconds());
        }
    }
}