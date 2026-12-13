
package com.makanak.person8.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class SalesReportDAO {

    // Total sales based on successful payments
    public BigDecimal getTotalSales(LocalDate startDate, LocalDate endDate)
            throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM payments
            WHERE payment_date >= ?
              AND payment_date < ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate.plusDays(1)));

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    // Number of paid orders
    public int getPaidOrdersCount(LocalDate startDate, LocalDate endDate)
            throws SQLException {

        String sql = """
            SELECT COUNT(DISTINCT order_id)
            FROM payments
            WHERE payment_date >= ?
              AND payment_date < ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate.plusDays(1)));

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Sales grouped by payment method
    public Map<String, BigDecimal> getSalesByPaymentMethod(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        String sql = """
            SELECT payment_method, COALESCE(SUM(amount), 0) AS total
            FROM payments
            WHERE payment_date >= ?
              AND payment_date < ?
            GROUP BY payment_method
            """;

        Map<String, BigDecimal> result = new LinkedHashMap<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate.plusDays(1)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("payment_method"),
                               rs.getBigDecimal("total"));
                }
            }
        }

        return result;
    }

    // Best-selling items
    public Map<String, Integer> getBestSellingItems(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        String sql = """
            SELECT mi.item_name, SUM(oi.quantity) AS total_quantity
            FROM order_items oi
            JOIN menu_items mi ON oi.item_id = mi.item_id
            JOIN orders o ON oi.order_id = o.order_id
            JOIN payments p ON o.order_id = p.order_id
            WHERE p.payment_date >= ?
              AND p.payment_date < ?
            GROUP BY mi.item_id, mi.item_name
            ORDER BY total_quantity DESC
            LIMIT 10
            """;

        Map<String, Integer> result = new LinkedHashMap<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate.plusDays(1)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(
                        rs.getString("item_name"),
                        rs.getInt("total_quantity")
                    );
                }
            }
        }

        return result;
    }

    // Daily sales totals for the chart
    public Map<LocalDate, BigDecimal> getDailySales(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        String sql = """
            SELECT DATE(payment_date) AS sale_date,
                   SUM(amount) AS daily_total
            FROM payments
            WHERE payment_date >= ?
              AND payment_date < ?
            GROUP BY DATE(payment_date)
            ORDER BY sale_date
            """;

        Map<LocalDate, BigDecimal> result = new LinkedHashMap<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate.plusDays(1)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(
                        rs.getDate("sale_date").toLocalDate(),
                        rs.getBigDecimal("daily_total")
                    );
                }
            }
        }

        return result;
    }


}
