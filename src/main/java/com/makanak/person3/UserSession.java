package com.makanak.person3;

public class UserSession {

    private static int employeeId;
    private static String username;
    private static String role;

    private static boolean loggedIn = false;

    // Start a new session
    public static void startSession(int id, String user, String userRole) {

        employeeId = id;
        username = user;
        role = userRole;

        loggedIn = true;
    }

    // Get current employee ID
    public static int getEmployeeId() {
        return employeeId;
    }

    // Get current username
    public static String getUsername() {
        return username;
    }

    // Get current user role
    public static String getRole() {
        return role;
    }

    // Check if a user is logged in
    public static boolean isLoggedIn() {
        return loggedIn;
    }

    // End current session
    public static void logout() {

        employeeId = 0;
        username = null;
        role = null;

        loggedIn = false;
    }
}