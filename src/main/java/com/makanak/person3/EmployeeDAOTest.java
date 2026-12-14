package com.makanak.person3;

public class EmployeeDAOTest {

    public static void main(String[] args) {

        EmployeeDAO employeeDAO = new EmployeeDAO();

        Employee employee = employeeDAO.findByUsername("ahmed01");

        if (employee != null) {

            System.out.println("Employee found successfully!");
            System.out.println("ID: " + employee.getEmployeeId());
            System.out.println("Name: " + employee.getFullName());
            System.out.println("Username: " + employee.getUsername());
            System.out.println("Role: " + employee.getRole());
            System.out.println("Active: " + employee.isActive());

        } else {
            System.out.println("Employee not found or database connection failed.");
        }
    }
}