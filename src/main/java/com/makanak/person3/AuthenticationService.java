package com.makanak.person3;

public class AuthenticationService {

    private final EmployeeDAO employeeDAO;
    private final PasswordHasher passwordHasher;

    public AuthenticationService() {
        this.employeeDAO = new EmployeeDAO();
        this.passwordHasher = new PasswordHasher();
    }

    // Constructor for testing
    AuthenticationService(EmployeeDAO employeeDAO, PasswordHasher passwordHasher) {
        this.employeeDAO = employeeDAO;
        this.passwordHasher = passwordHasher;
    }

    public Employee authenticate(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        Employee employee = employeeDAO.findByUsername(username.trim());

        if (employee == null) {
            return null;
        }

        if (!employee.isActive()) {
            return null;
        }

        if (!passwordHasher.verifyPassword(
                password,
                employee.getPasswordHash())) {
            return null;
        }

        return employee;
    }
}