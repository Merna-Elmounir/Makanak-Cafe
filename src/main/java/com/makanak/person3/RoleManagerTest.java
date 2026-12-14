package com.makanak.person3;

public class RoleManagerTest {

    public static void main(String[] args) {

        RoleManager roleManager = new RoleManager();

        System.out.println(
                roleManager.getDashboard("Waiter")
        );

        System.out.println(
                roleManager.getDashboard("Cashier")
        );

        System.out.println(
                roleManager.getDashboard("Employer")
        );

        System.out.println(
                roleManager.isValidRole("Manager")
        );
        System.out.println(roleManager.getDashboard("waiter"));
        System.out.println(roleManager.getDashboard("CASHIER"));
        System.out.println(roleManager.getDashboard("Unknown"));
        System.out.println(roleManager.getDashboard(null));
    }
}