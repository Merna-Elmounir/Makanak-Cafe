
package com.makanak.person8.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private int paymentId;
    private String orderNumber;
    private LocalDateTime paymentDate;
    private String cashierName;
    private BigDecimal amount;
    private String paymentMethod;

    public Payment(
            int paymentId,
            String orderNumber,
            LocalDateTime paymentDate,
            String cashierName,
            BigDecimal amount,
            String paymentMethod) {

        this.paymentId = paymentId;
        this.orderNumber = orderNumber;
        this.paymentDate = paymentDate;
        this.cashierName = cashierName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getCashierName() {
        return cashierName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}
