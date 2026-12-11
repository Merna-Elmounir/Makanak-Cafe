package com.makanak.cafe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // Temporary demo data
        // Will be connected to Login System later

        model.addAttribute("employeeName", "Demo Employee");

        model.addAttribute("role", "EMPLOYER");

        return "dashboard";
    }
}
