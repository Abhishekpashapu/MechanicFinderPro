package com.mechanicfinder.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String landingPage() {
        return "index";
    }

    @GetMapping("/mechanic/{id}")
    public String mechanicDetailsPage() {
        return "mechanic-details";
    }

    @GetMapping("/admin")
    public String adminPanelPage() {
        return "admin-panel";
    }
}
