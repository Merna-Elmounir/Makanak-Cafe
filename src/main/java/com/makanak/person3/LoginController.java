package com.makanak.person3;

public class LoginController {

    private RoleManager roleManager = new RoleManager();

    // Check username and password fields
    public String validateLogin(String username, String password) {

        if ((username == null || username.trim().isEmpty())
                && (password == null || password.isEmpty())) {
            return "Please enter your username and password.";
        }

        if (username == null || username.trim().isEmpty()) {
            return "Username is required.";
        }

        if (password == null || password.isEmpty()) {
            return "Password is required.";
        }

        return null;
    }

    // Complete login after successful database authentication
    public String completeLogin(int employeeId, String username, String role) {

        if (employeeId <= 0 || username == null || username.trim().isEmpty()) {
            return null;
        }

        if (!roleManager.isValidRole(role)) {
            return null;
        }

        UserSession.startSession(employeeId, username, role);

        return roleManager.getDashboard(role);
    }

    // Logout current user
    public void logout() {
        UserSession.logout();
    }
}