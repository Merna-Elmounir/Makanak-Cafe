package com.makanak.model;

/**
 * Placeholder for the logged-in employee.
 *
 * The login module will later pass the real name and role into
 * {@link com.makanak.controller.MenuController}. These demonstration
 * values are only used while that module is not connected.
 */
public class StaffContext {

    private final String employeeName;
    private final String role;

    public StaffContext(String employeeName, String role) {
        this.employeeName = employeeName;
        this.role = role;
    }

    public static StaffContext demonstrationWaiter() {
        return new StaffContext("Sara Magdy", "Waiter");
    }

    public static StaffContext demonstrationCashier() {
        return new StaffContext("Omar Hassan", "Cashier");
    }

    /**
     * Maps a login role name to demonstration staff until the login module
     * supplies the real employee. Waiter and Cashier both open the same menu.
     */
    public static StaffContext demonstrationForRole(String role) {
        if (role != null && role.equalsIgnoreCase("Cashier")) {
            return demonstrationCashier();
        }
        return demonstrationWaiter();
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getRole() {
        return role;
    }
}
