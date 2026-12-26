package com.atharva.taskflow.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL =
            System.getenv().getOrDefault(
                    "TASKFLOW_DB_URL",
                    "jdbc:mysql://localhost:3306/taskflow"
            );

    private static final String USERNAME =
            System.getenv().getOrDefault(
                    "TASKFLOW_DB_USERNAME",
                    "taskflow_user"
            );

    private static final String PASSWORD =
            System.getenv("TASKFLOW_DB_PASSWORD");

    private DatabaseConnection() {
        // Prevent object creation
    }

    public static Connection getConnection() throws SQLException {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new IllegalStateException(
                    "TASKFLOW_DB_PASSWORD is not configured"
            );
        }

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }
}