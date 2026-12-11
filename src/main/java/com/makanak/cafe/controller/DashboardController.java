package com.makanak.cafe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private void attachDemoUser(Model model) {
        // Temporary demo data until Login / Session system is connected
        model.addAttribute("employeeName", "Demo Employee");
        model.addAttribute("role", "EMPLOYER");
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        attachDemoUser(model);
        return "dashboard";
    }

    // Waiter routes
    @GetMapping("/menu")
    public String menu(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Menu");
        model.addAttribute("activePage", "menu");
        return "placeholder";
    }

    @GetMapping("/orders/create")
    public String createOrder(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Create Order");
        model.addAttribute("activePage", "create-order");
        return "placeholder";
    }

    @GetMapping("/tables")
    public String tables(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Tables");
        model.addAttribute("activePage", "tables");
        return "placeholder";
    }

    @GetMapping("/orders/active")
    public String activeOrders(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Active Orders");
        model.addAttribute("activePage", "active-orders");
        return "placeholder";
    }

    // Cashier routes
    @GetMapping("/cashier/pending-bills")
    public String pendingBills(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Pending Bills");
        model.addAttribute("activePage", "pending-bills");
        return "placeholder";
    }

    // Employer routes
    @GetMapping("/employer/employees")
    public String employees(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Employees");
        model.addAttribute("activePage", "employees");
        return "placeholder";
    }

    @GetMapping("/employer/shifts")
    public String shifts(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Shifts");
        model.addAttribute("activePage", "shifts");
        return "placeholder";
    }

    @GetMapping("/employer/menu")
    public String menuManagement(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Menu Management");
        model.addAttribute("activePage", "menu-management");
        return "placeholder";
    }

    @GetMapping("/employer/offers")
    public String offers(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Offers");
        model.addAttribute("activePage", "offers");
        return "placeholder";
    }

    @GetMapping("/employer/reports")
    public String reports(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Reports");
        model.addAttribute("activePage", "reports");
        return "placeholder";
    }

    @GetMapping("/employer/history")
    public String history(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "History");
        model.addAttribute("activePage", "history");
        return "placeholder";
    }

    @GetMapping("/employer/settings")
    public String settings(Model model) {
        attachDemoUser(model);
        model.addAttribute("pageTitle", "Settings");
        model.addAttribute("activePage", "settings");
        return "placeholder";
    }

    // Temporary logout redirect until Authentication controller handles it
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/dashboard";
    }
}