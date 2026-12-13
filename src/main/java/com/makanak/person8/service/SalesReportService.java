
package com.makanak.person8.service;

import com.makanak.person8.database.SalesReportDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

public class SalesReportService {

    private final SalesReportDAO salesReportDAO;

    public SalesReportService() {
        this.salesReportDAO = new SalesReportDAO();
    }

    public BigDecimal getTotalSales(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        return salesReportDAO.getTotalSales(startDate, endDate);
    }

    public int getPaidOrdersCount(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        return salesReportDAO.getPaidOrdersCount(startDate, endDate);
    }

    public Map<String, BigDecimal> getSalesByPaymentMethod(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        return salesReportDAO.getSalesByPaymentMethod(startDate, endDate);
    }

    public Map<String, Integer> getBestSellingItems(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        return salesReportDAO.getBestSellingItems(startDate, endDate);
    }

    public Map<LocalDate, BigDecimal> getDailySales(
            LocalDate startDate, LocalDate endDate) throws SQLException {

        return salesReportDAO.getDailySales(startDate, endDate);
    }


}
