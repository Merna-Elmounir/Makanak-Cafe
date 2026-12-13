
package com.makanak.person8.service;

import com.makanak.person8.database.OrderDAO;
import com.makanak.person8.model.Order;

import java.sql.SQLException;
import java.util.List;

public class OrderService {

    private final OrderDAO orderDAO;

    public OrderService() {
        this.orderDAO = new OrderDAO();
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.getAllOrders();
    }

    public List<Order> searchOrders(String keyword)
            throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllOrders();
        }

        return orderDAO.searchOrders(keyword.trim());
    }
}
