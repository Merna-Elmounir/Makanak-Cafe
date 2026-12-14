package com.makanak.person3;

public class RoleManager {

    public static final String WAITER = "Waiter";
    public static final String CASHIER = "Cashier";
    public static final String EMPLOYER = "Employer";

    // Check whether the role is valid
    public boolean isValidRole(String role) {

        if (role == null) {
            return false;
        }

        return role.equalsIgnoreCase(WAITER)
                || role.equalsIgnoreCase(CASHIER)
                || role.equalsIgnoreCase(EMPLOYER);
    }

    // Get the dashboard assigned to the role
    public String getDashboard(String role) {

        if (!isValidRole(role)) {
            return null;
        }

        if (role.equalsIgnoreCase(WAITER)) {
            return "WaiterDashboard";
        }

        if (role.equalsIgnoreCase(CASHIER)) {
            return "CashierDashboard";
        }

        if (role.equalsIgnoreCase(EMPLOYER)) {
            return "EmployerDashboard";
        }

        return null;
    }
}