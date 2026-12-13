
package com.makanak.person8.database;

import com.makanak.person8.model.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // Get all orders from database
    public List<Order> getAllOrders() throws SQLException {

        List<Order> orders = new ArrayList<>();

        String sql =
            "SELECT o.order_id, o.order_number, o.created_at, " +
            "o.order_type, ct.table_number, e.full_name, " +
            "o.total_amount, o.order_status, o.payment_status " +
            "FROM orders o " +
            "JOIN employees e ON o.employee_id = e.employee_id " +
            "LEFT JOIN cafe_tables ct ON o.table_id = ct.table_id " +
            "ORDER BY o.created_at DESC";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Timestamp timestamp =
                    result.getTimestamp("created_at");

                Order order = new Order(
                    result.getInt("order_id"),
                    result.getString("order_number"),
                    timestamp.toLocalDateTime(),
                    result.getString("order_type"),
                    (Integer) result.getObject("table_number"),
                    result.getString("full_name"),
                    result.getBigDecimal("total_amount"),
                    result.getString("order_status"),
                    result.getString("payment_status")
                );

                orders.add(order);
            }
        }

        return orders;
    }

    // Search orders by order number
    public List<Order> searchOrders(String keyword)
            throws SQLException {

        List<Order> orders = new ArrayList<>();

        String sql =
            "SELECT o.order_id, o.order_number, o.created_at, " +
            "o.order_type, ct.table_number, e.full_name, " +
            "o.total_amount, o.order_status, o.payment_status " +
            "FROM orders o " +
            "JOIN employees e ON o.employee_id = e.employee_id " +
            "LEFT JOIN cafe_tables ct ON o.table_id = ct.table_id " +
            "WHERE o.order_number LIKE ? " +
            "ORDER BY o.created_at DESC";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Timestamp timestamp =
                        result.getTimestamp("created_at");

                    Order order = new Order(
                        result.getInt("order_id"),
                        result.getString("order_number"),
                        timestamp.toLocalDateTime(),
                        result.getString("order_type"),
                        (Integer) result.getObject("table_number"),
                        result.getString("full_name"),
                        result.getBigDecimal("total_amount"),
                        result.getString("order_status"),
                        result.getString("payment_status")
                    );

                    orders.add(order);
                }
            }
        }

        return orders;
    }
}
