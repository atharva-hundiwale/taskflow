package com.atharva.taskflow;

import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;

public class Main {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("           TASKFLOW V1");
        System.out.println("================================");

        // Create a task
        Task task1 = new Task(
                101,
                "AI Model Training",
                TaskPriority.HIGH,
                4,
                8192,
                10000
        );

        System.out.println("\nTask Created:");
        System.out.println(task1);

        // Queue task
        task1.queue();
        System.out.println("\nTask Status: " + task1.getStatus());

        // Start task
        task1.start();
        System.out.println("Task Status: " + task1.getStatus());

        // Complete task
        task1.complete();
        System.out.println("Task Status: " + task1.getStatus());

        // Display timestamps
        System.out.println("\nExecution Details");
        System.out.println("Created At: " + task1.getCreatedAt());
        System.out.println("Started At: " + task1.getStartedAt());
        System.out.println("Completed At: " + task1.getCompletedAt());

        System.out.println("\nTaskFlow demonstration finished.");
    }
}