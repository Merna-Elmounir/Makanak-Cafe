package com.makanak.person3;

public class Employee {

    private int employeeId;
    private String fullName;
    private String username;
    private String passwordHash;
    private String role;
    private boolean active;

    public Employee(int employeeId, String fullName, String username,
                    String passwordHash, String role, boolean active) {

        this.employeeId = employeeId;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

}