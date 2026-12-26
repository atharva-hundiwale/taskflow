package com.atharva.taskflow.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(
        named = "TASKFLOW_DB_PASSWORD",
        matches = ".+"
)
@EnabledIfEnvironmentVariable(
        named = "TASKFLOW_DB_URL",
        matches = "jdbc:mysql://localhost:3306/taskflow_test"
)
class DatabaseConnectionTest {

    @Test
    void shouldConnectToMySQL() throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             Statement statement =
                     connection.createStatement();

             ResultSet resultSet =
                     statement.executeQuery("SELECT 1")) {

            assertTrue(connection.isValid(5));

            assertEquals(
                    "taskflow_test",
                    connection.getCatalog()
            );

            assertTrue(resultSet.next());

            assertEquals(1, resultSet.getInt(1));
        }
    }
}