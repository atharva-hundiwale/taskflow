package com.atharva.taskflow;

import com.atharva.taskflow.execution.ExecutionEngine;
import com.atharva.taskflow.resource.ResourceManager;
import com.atharva.taskflow.scheduler.TaskScheduler;
import com.atharva.taskflow.service.TaskManager;
import com.atharva.taskflow.ui.ConsoleDashboard;

public class Main {

    public static void main(String[] args) {

        // Initialize task management
        TaskManager taskManager = new TaskManager();

        // Initialize priority scheduler
        TaskScheduler scheduler = new TaskScheduler();

        // Initialize simulated server resources
        ResourceManager resources =
                new ResourceManager(8, 16384);

        // Initialize execution engine
        ExecutionEngine engine = new ExecutionEngine(
                taskManager,
                scheduler,
                resources
        );

        // Initialize console dashboard
        ConsoleDashboard dashboard = new ConsoleDashboard(
                taskManager,
                scheduler,
                resources,
                engine
        );

        // Launch application
        dashboard.start();
    }
}