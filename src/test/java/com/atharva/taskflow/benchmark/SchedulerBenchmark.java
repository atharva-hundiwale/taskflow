package com.atharva.taskflow.benchmark;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.scheduler.TaskScheduler;

public class SchedulerBenchmark {

    public static void main(String[] args) {

        int[] taskCounts = {100, 500, 1000, 5000};

        System.out.println("==========================================");
        System.out.println("       TASKFLOW SCHEDULER BENCHMARK");
        System.out.println("==========================================");

        // JVM warm-up
        runBenchmark(500);

        System.out.printf(
                "%-12s %-18s %-18s%n",
                "TASKS", "TOTAL TIME (ms)", "AVG TIME (ms)");

        for (int count : taskCounts) {

            double totalTime = runBenchmark(count);

            double averageTime = totalTime / count;

            System.out.printf(
                    "%-12d %-18.3f %-18.6f%n",
                    count, totalTime, averageTime);
        }
    }

    private static double runBenchmark(int taskCount) {

        TaskScheduler scheduler = new TaskScheduler();

        TaskPriority[] priorities = TaskPriority.values();

        // Generate and submit tasks
        for (int i = 1; i <= taskCount; i++) {

            Task task = new Task(
                    i,
                    "Task-" + i,
                    priorities[(i - 1) % priorities.length],
                    1,
                    512,
                    1000);

            scheduler.submitTask(task);
        }

        // Start measuring scheduling time
        long startTime = System.nanoTime();

        for (int i = 0; i < taskCount; i++) {

            Task task = scheduler.getNextTask();

            if (task == null) {
                throw new IllegalStateException(
                        "Scheduler returned an unexpected null task");
            }
        }

        long endTime = System.nanoTime();

        // Convert nanoseconds to milliseconds
        return (endTime - startTime) / 1_000_000.0;
    }
}