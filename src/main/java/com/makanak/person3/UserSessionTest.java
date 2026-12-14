package com.makanak.person3;

public class UserSessionTest {

    public static void main(String[] args) {

        // Check before login
        System.out.println("Before Login:");
        System.out.println(UserSession.isLoggedIn());

        // Start session
        UserSession.startSession(101, "fatma", "Employer");

        // Check session data
        System.out.println("\nAfter Login:");
        System.out.println("Logged In: " + UserSession.isLoggedIn());
        System.out.println("Employee ID: " + UserSession.getEmployeeId());
        System.out.println("Username: " + UserSession.getUsername());
        System.out.println("Role: " + UserSession.getRole());

        // Logout
        UserSession.logout();

        // Check after logout
        System.out.println("\nAfter Logout:");
        System.out.println("Logged In: " + UserSession.isLoggedIn());
        System.out.println("Username: " + UserSession.getUsername());
        System.out.println("Role: " + UserSession.getRole());
    }
}