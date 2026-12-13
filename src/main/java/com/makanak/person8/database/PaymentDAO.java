
package com.makanak.person8.database;

import com.makanak.person8.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public List<Payment> getAllPayments() throws SQLException {

        List<Payment> payments = new ArrayList<>();

        String sql = """
            SELECT p.payment_id, o.order_number, p.payment_date,
                   e.full_name AS cashier_name, p.amount, p.payment_method
            FROM payments p
            JOIN orders o ON p.order_id = o.order_id
            JOIN employees e ON p.cashier_id = e.employee_id
            ORDER BY p.payment_date DESC
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Timestamp timestamp = result.getTimestamp("payment_date");

                Payment payment = new Payment(
                    result.getInt("payment_id"),
                    result.getString("order_number"),
                    timestamp.toLocalDateTime(),
                    result.getString("cashier_name"),
                    result.getBigDecimal("amount"),
                    result.getString("payment_method")
                );

                payments.add(payment);
            }
        }

        return payments;
    }

    public List<Payment> searchPayments(String keyword) throws SQLException {

        List<Payment> payments = new ArrayList<>();

        String sql = """
            SELECT p.payment_id, o.order_number, p.payment_date,
                   e.full_name AS cashier_name, p.amount, p.payment_method
            FROM payments p
            JOIN orders o ON p.order_id = o.order_id
            JOIN employees e ON p.cashier_id = e.employee_id
            WHERE o.order_number LIKE ?
            ORDER BY p.payment_date DESC
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Timestamp timestamp = result.getTimestamp("payment_date");

                    Payment payment = new Payment(
                        result.getInt("payment_id"),
                        result.getString("order_number"),
                        timestamp.toLocalDateTime(),
                        result.getString("cashier_name"),
                        result.getBigDecimal("amount"),
                        result.getString("payment_method")
                    );

                    payments.add(payment);
                }
            }
        }

        return payments;
    }
}
