
package com.makanak.person8.service;

import com.makanak.person8.database.PaymentDAO;
import com.makanak.person8.model.Payment;

import java.sql.SQLException;
import java.util.List;

public class PaymentService {

    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
    }

    public List<Payment> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }

    public List<Payment> searchPayments(String keyword) throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllPayments();
        }

        return paymentDAO.searchPayments(keyword.trim());
    }
}
