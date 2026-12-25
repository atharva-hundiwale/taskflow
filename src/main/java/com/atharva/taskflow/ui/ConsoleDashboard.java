package com.atharva.taskflow.ui;

import com.atharva.taskflow.execution.ExecutionEngine;
import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.resource.ResourceManager;
import com.atharva.taskflow.scheduler.TaskScheduler;
import com.atharva.taskflow.service.TaskManager;
import com.atharva.taskflow.analytics.PerformanceAnalytics;

import java.util.Locale;
import java.util.Scanner;

public class ConsoleDashboard {

    private final TaskManager taskManager;
    private final TaskScheduler scheduler;
    private final ResourceManager resources;
    private final ExecutionEngine engine;
    private final Scanner scanner;
    private final PerformanceAnalytics analytics;

    // Constructor
    public ConsoleDashboard(
            TaskManager taskManager,
            TaskScheduler scheduler,
            ResourceManager resources,
            ExecutionEngine engine) {

        this.taskManager = taskManager;
        this.scheduler = scheduler;
        this.resources = resources;
        this.engine = engine;
        this.scanner = new Scanner(System.in);
        this.analytics = new PerformanceAnalytics(taskManager);
    }

    // Start the dashboard
    public void start() {

        boolean running = true;

        while (running) {

            displayMenu();

            try {

                int choice = Integer.parseInt(
                        scanner.nextLine().trim());

                switch (choice) {

                    case 1 -> submitTask();

                    case 2 -> viewAllTasks();

                    case 3 -> searchTask();

                    case 4 -> viewNextTask();

                    case 5 -> engine.executeNextTask();

                    case 6 -> engine.executeAllTasks();

                    case 7 -> cancelTask();

                    case 8 -> viewResources();

                    case 9 -> viewStatistics();

                    case 10 -> scheduler.displayQueueDetails();

                    case 11 -> analytics.displayPerformanceReport();

                    case 0 -> {
                        running = false;
                        System.out.println(
                                "\nTaskFlow shutting down...");
                    }

                    default -> System.out.println(
                            "\nInvalid menu choice.");
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "\nPlease enter a valid number.");

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                System.out.println(
                        "\nError: " + e.getMessage());

            } catch (java.util.NoSuchElementException e) {

                System.out.println("\nInput closed.");
                break;
            }

            if (Thread.currentThread().isInterrupted()) {
                break;
            }

            if (running) {

                System.out.println(
                        "\nPress Enter to continue...");

                if (!scanner.hasNextLine()) {
                    break;
                }

                scanner.nextLine();
            }
        }
    }

    // Display dashboard menu
    private void displayMenu() {

        System.out.println();
        System.out.println("================================================");
        System.out.println("                  TASKFLOW V1");
        System.out.println("           RESOURCE MANAGEMENT SYSTEM");
        System.out.println("================================================");

        System.out.println("\n CPU Available    : "
                + resources.getAvailableCpu()
                + " / " + resources.getTotalCpu()
                + " Cores");

        System.out.println(" RAM Available    : "
                + resources.getAvailableRam()
                + " / " + resources.getTotalRam()
                + " MB");

        System.out.println(" Registered Tasks : "
                + taskManager.getTotalTasks());

        System.out.println(" Waiting Tasks    : "
                + scheduler.getQueueSize());

        System.out.println("\n================================================");

        System.out.println("  1. Submit New Task");
        System.out.println("  2. View All Tasks");
        System.out.println("  3. Search Task by ID");
        System.out.println("  4. View Next Scheduled Task");
        System.out.println("  5. Execute Next Task");
        System.out.println("  6. Execute All Tasks");
        System.out.println("  7. Cancel Task");
        System.out.println("  8. View Resource Utilization");
        System.out.println("  9. View Task Statistics");
        System.out.println(" 10. View Scheduling Queue & Aging");
        System.out.println(" 11. View Performance Report");
        System.out.println("  0. Exit");

        System.out.println("================================================");

        System.out.print(" Enter your choice: ");
    }

    // Submit a task dynamically
    private void submitTask() {

        System.out.println("\n--- SUBMIT NEW TASK ---");

        System.out.print("Task ID: ");
        long id = Long.parseLong(scanner.nextLine().trim());

        System.out.print("Task Name: ");
        String name = scanner.nextLine();

        System.out.println(
                "Priority: LOW / MEDIUM / HIGH / CRITICAL");

        System.out.print("Enter Priority: ");

        TaskPriority priority = TaskPriority.valueOf(
                scanner.nextLine().trim()
                        .toUpperCase(Locale.ROOT));

        System.out.print("Required CPU Cores: ");
        int cpu = Integer.parseInt(
                scanner.nextLine().trim());

        System.out.print("Required RAM (MB): ");
        int ram = Integer.parseInt(
                scanner.nextLine().trim());

        System.out.print("Execution Time (seconds): ");
        long seconds = Long.parseLong(
                scanner.nextLine().trim());

        // Prevent excessively long simulation delays
        if (seconds < 1 || seconds > 60) {
            throw new IllegalArgumentException(
                    "Execution time must be between 1 and 60 seconds");
        }

        Task task = new Task(
                id,
                name,
                priority,
                cpu,
                ram,
                seconds * 1000
        );

        engine.submitTask(task);

        System.out.println("Task submitted successfully.");
    }

    // Display all registered tasks
    private void viewAllTasks() {

        if (taskManager.getTotalTasks() == 0) {

            System.out.println("\nNo registered tasks.");
            return;
        }

        System.out.println("\n--- ALL REGISTERED TASKS ---");

        System.out.printf(
                "%-8s %-25s %-12s %-12s %-8s %-10s%n",
                "ID", "NAME", "PRIORITY",
                "STATUS", "CPU", "RAM(MB)");

        for (Task task : taskManager.getAllTasks()) {

            System.out.printf(
                    "%-8d %-25s %-12s %-12s %-8d %-10d%n",
                    task.getTaskId(),
                    task.getTaskName(),
                    task.getPriority(),
                    task.getStatus(),
                    task.getRequiredCpu(),
                    task.getRequiredRam()
            );
        }
    }

    // Search task by ID
    private void searchTask() {

        System.out.print("\nEnter Task ID: ");

        long id = Long.parseLong(
                scanner.nextLine().trim());

        Task task = taskManager.getTaskById(id);

        System.out.println("\n--- TASK DETAILS ---");

        System.out.println("ID         : " + task.getTaskId());
        System.out.println("Name       : " + task.getTaskName());
        System.out.println("Priority   : " + task.getPriority());
        System.out.println("Status     : " + task.getStatus());
        System.out.println("CPU        : " + task.getRequiredCpu());
        System.out.println("RAM        : " + task.getRequiredRam());
        System.out.println("Created    : " + task.getCreatedAt());
        System.out.println("Started    : " + task.getStartedAt());
        System.out.println("Finished   : " + task.getCompletedAt());
    }

    // View next scheduled task
    private void viewNextTask() {

        Task task = scheduler.peekNextTask();

        if (task == null) {

            System.out.println("\nScheduling queue is empty.");
            return;
        }

        System.out.println("\n--- NEXT SCHEDULED TASK ---");
        System.out.println(task);
    }

    // Cancel an existing task
    private void cancelTask() {

        System.out.print("\nEnter Task ID to cancel: ");

        long id = Long.parseLong(
                scanner.nextLine().trim());

        taskManager.cancelTask(id);

        System.out.println("Task cancelled successfully.");
    }

    // View resource utilization
    private void viewResources() {

        System.out.println("\n--- RESOURCE UTILIZATION ---");

        System.out.println(resources);

        System.out.println("Active Allocations: "
                + resources.getAllocatedTaskCount());
    }

    // Display task statistics
    private void viewStatistics() {

        System.out.println("\n--- TASK STATISTICS ---");

        System.out.println("TOTAL: "
                + taskManager.getTotalTasks());

        for (TaskStatus status : TaskStatus.values()) {

            int count = taskManager
                    .getTasksByStatus(status)
                    .size();

            System.out.printf(
                    "%-12s : %d%n",
                    status,
                    count);
        }
    }
}