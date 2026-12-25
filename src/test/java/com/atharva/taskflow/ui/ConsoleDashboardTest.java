package com.atharva.taskflow.ui;

import com.atharva.taskflow.execution.ExecutionEngine;
import com.atharva.taskflow.model.Task;
import com.atharva.taskflow.model.TaskPriority;
import com.atharva.taskflow.model.TaskStatus;
import com.atharva.taskflow.resource.ResourceManager;
import com.atharva.taskflow.scheduler.TaskScheduler;
import com.atharva.taskflow.service.TaskManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleDashboardTest {

    private TaskManager taskManager;
    private TaskScheduler scheduler;
    private ResourceManager resources;
    private ExecutionEngine engine;

    private InputStream originalInput;
    private PrintStream originalOutput;

    private ByteArrayOutputStream outputStream;

    @BeforeEach
    void setUp() {

        originalInput = System.in;
        originalOutput = System.out;

        outputStream = new ByteArrayOutputStream();

        System.setOut(new PrintStream(
                outputStream, true, StandardCharsets.UTF_8));

        taskManager = new TaskManager();

        scheduler = new TaskScheduler();

        resources = new ResourceManager(8, 16384);

        engine = new ExecutionEngine(
                taskManager,
                scheduler,
                resources);
    }

    @AfterEach
    void tearDown() {

        System.setIn(originalInput);
        System.setOut(originalOutput);
    }

    // Simulate keyboard input
    private String runDashboard(String input) {

        System.setIn(new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)));

        ConsoleDashboard dashboard = new ConsoleDashboard(
                taskManager,
                scheduler,
                resources,
                engine);

        dashboard.start();

        return outputStream.toString(StandardCharsets.UTF_8);
    }

    // Create a sample task
    private Task createSampleTask() {

        return new Task(
                101,
                "AI Training",
                TaskPriority.HIGH,
                4,
                8192,
                10);
    }

    // Test 1: Display dashboard
    @Test
    void shouldDisplayDashboard() {

        String output = runDashboard("0\n");

        assertTrue(output.contains("TASKFLOW V1"));
        assertTrue(output.contains("Submit New Task"));
    }

    // Test 2: Exit application
    @Test
    void shouldExitSuccessfully() {

        String output = runDashboard("0\n");

        assertTrue(output.contains(
                "TaskFlow shutting down"));
    }

    // Test 3: Submit valid task
    @Test
    void shouldSubmitTaskSuccessfully() {

        String input =
                "1\n101\nAI Training\nHIGH\n4\n8192\n2\n\n0\n";

        String output = runDashboard(input);

        assertTrue(output.contains(
                "Task submitted successfully"));

        assertEquals(1, taskManager.getTotalTasks());

        assertEquals(TaskStatus.QUEUED,
                taskManager.getTaskById(101).getStatus());
    }

    // Test 4: Empty task list
    @Test
    void shouldDisplayEmptyTaskList() {

        String output = runDashboard("2\n\n0\n");

        assertTrue(output.contains("No registered tasks"));
    }

    // Test 5: Display registered tasks
    @Test
    void shouldDisplayRegisteredTasks() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("2\n\n0\n");

        assertTrue(output.contains("ALL REGISTERED TASKS"));
        assertTrue(output.contains("AI Training"));
        assertTrue(output.contains("QUEUED"));
    }

    // Test 6: Search existing task
    @Test
    void shouldFindExistingTask() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("3\n101\n\n0\n");

        assertTrue(output.contains("TASK DETAILS"));
        assertTrue(output.contains("AI Training"));
    }

    // Test 7: Search missing task
    @Test
    void shouldHandleMissingTask() {

        String output = runDashboard("3\n999\n\n0\n");

        assertTrue(output.contains("Task not found"));
    }

    // Test 8: View next scheduled task
    @Test
    void shouldDisplayNextTask() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("4\n\n0\n");

        assertTrue(output.contains("NEXT SCHEDULED TASK"));

        assertEquals(1, scheduler.getQueueSize());
    }

    // Test 9: View empty scheduling queue
    @Test
    void shouldHandleEmptyQueue() {

        String output = runDashboard("4\n\n0\n");

        assertTrue(output.contains(
                "Scheduling queue is empty"));
    }

    // Test 10: Execute next task
    @Test
    void shouldExecuteNextTask() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("5\n\n0\n");

        assertTrue(output.contains("[COMPLETED]"));

        assertEquals(TaskStatus.COMPLETED,
                taskManager.getTaskById(101).getStatus());
    }

    // Test 11: Execute all tasks
    @Test
    void shouldExecuteAllTasks() {

        engine.submitTask(createSampleTask());

        engine.submitTask(new Task(
                102, "Backup",
                TaskPriority.MEDIUM,
                2, 1024, 10));

        String output = runDashboard("6\n\n0\n");

        assertTrue(output.contains("EXECUTION STOPPED"));

        assertEquals(2,
                taskManager.getTasksByStatus(
                        TaskStatus.COMPLETED).size());

        assertTrue(scheduler.isEmpty());
    }

    // Test 12: Cancel task
    @Test
    void shouldCancelTask() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("7\n101\n\n0\n");

        assertTrue(output.contains(
                "Task cancelled successfully"));

        assertEquals(TaskStatus.CANCELLED,
                taskManager.getTaskById(101).getStatus());
    }

    // Test 13: View resources
    @Test
    void shouldDisplayResources() {

        String output = runDashboard("8\n\n0\n");

        assertTrue(output.contains("RESOURCE UTILIZATION"));
        assertTrue(output.contains("Active Allocations"));
    }

    // Test 14: View statistics
    @Test
    void shouldDisplayStatistics() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("9\n\n0\n");

        assertTrue(output.contains("TASK STATISTICS"));
        assertTrue(output.contains("QUEUED"));
        assertTrue(output.contains("COMPLETED"));
    }

    // Test 15: Display scheduling queue and aging
    @Test
    void shouldDisplaySchedulingQueue() {

        engine.submitTask(createSampleTask());

        String output = runDashboard("10\n\n0\n");

        assertTrue(output.contains("SCHEDULING QUEUE"));
        assertTrue(output.contains("EFFECTIVE"));
        assertTrue(output.contains("WAIT (SEC)"));
    }

    // Test 16: Display empty scheduling queue
    @Test
    void shouldDisplayEmptySchedulingQueue() {

        String output = runDashboard("10\n\n0\n");

        assertTrue(output.contains(
                "Scheduling queue is empty"));
    }

    // Test 17: Performance report
    @Test
    void shouldDisplayPerformanceReport() {

        engine.submitTask(createSampleTask());

        engine.executeAllTasks();

        String output = runDashboard("11\n\n0\n");

        assertTrue(output.contains(
                "TASKFLOW PERFORMANCE REPORT"));

        assertTrue(output.contains("Throughput"));
        assertTrue(output.contains("Avg Waiting Time"));
    }

    // Test 18: Empty performance report
    @Test
    void shouldHandleEmptyPerformanceReport() {

        String output = runDashboard("11\n\n0\n");

        assertTrue(output.contains("No completed tasks"));
    }

    // Test 19: Invalid menu choice
    @Test
    void shouldRejectInvalidMenuChoice() {

        String output = runDashboard("99\n\n0\n");

        assertTrue(output.contains("Invalid menu choice"));
    }

    // Test 20: Non-numeric input
    @Test
    void shouldHandleNonNumericInput() {

        String output = runDashboard("abc\n\n0\n");

        assertTrue(output.contains(
                "Please enter a valid number"));
    }

    // Test 21: Invalid priority
    @Test
    void shouldRejectInvalidPriority() {

        String input =
                "1\n101\nAI Training\nURGENT\n\n0\n";

        String output = runDashboard(input);

        assertTrue(output.contains("Error:"));

        assertEquals(0, taskManager.getTotalTasks());
    }

    // Test 22: Invalid execution duration
    @Test
    void shouldRejectInvalidExecutionTime() {

        String input =
                "1\n101\nAI Training\nHIGH\n4\n8192\n0\n\n0\n";

        String output = runDashboard(input);

        assertTrue(output.contains(
                "Execution time must be between"));

        assertEquals(0, taskManager.getTotalTasks());
    }

    // Test 23: Excessive execution duration
    @Test
    void shouldRejectExcessiveExecutionTime() {

        String input =
                "1\n101\nAI Training\nHIGH\n4\n8192\n61\n\n0\n";

        String output = runDashboard(input);

        assertTrue(output.contains(
                "Execution time must be between"));

        assertEquals(0, taskManager.getTotalTasks());
    }

    // Test 24: Closed input stream
    @Test
    void shouldHandleClosedInput() {

        String output = runDashboard("");

        assertTrue(output.contains("Input closed"));
    }

    // Test 25: Duplicate task ID
    @Test
    void shouldRejectDuplicateTaskId() {

        engine.submitTask(createSampleTask());

        String input =
                "1\n101\nDuplicate\nLOW\n1\n512\n1\n\n0\n";

        String output = runDashboard(input);

        assertTrue(output.contains(
                "Task ID already exists"));

        assertEquals(1, taskManager.getTotalTasks());
    }
}