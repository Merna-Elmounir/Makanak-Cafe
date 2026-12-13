
package com.makanak.person8.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {

    private int orderId;
    private String orderNumber;
    private LocalDateTime orderDate;
    private String orderType;
    private Integer tableNumber;
    private String employeeName;
    private BigDecimal totalAmount;
    private String orderStatus;
    private String paymentStatus;

    public Order(
            int orderId,
            String orderNumber,
            LocalDateTime orderDate,
            String orderType,
            Integer tableNumber,
            String employeeName,
            BigDecimal totalAmount,
            String orderStatus,
            String paymentStatus) {

        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.orderDate = orderDate;
        this.orderType = orderType;
        this.tableNumber = tableNumber;
        this.employeeName = employeeName;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public String getOrderType() {
        return orderType;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}
