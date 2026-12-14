package com.makanak.person3;

import com.makanak.person8.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDAO {

    public Employee findByUsername(String username) {

        String sql = """
                SELECT
                    e.employee_id,
                    e.full_name,
                    e.username,
                    e.password_hash,
                    r.role_name,
                    e.is_active
                FROM employees e
                JOIN roles r ON e.role_id = r.role_id
                WHERE e.username = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        return new Employee(
                                result.getInt("employee_id"),
                                result.getString("full_name"),
                                result.getString("username"),
                                result.getString("password_hash"),
                                result.getString("role_name"),
                                result.getBoolean("is_active")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving employee data:");
            e.printStackTrace();
        }

        return null;
    }
}