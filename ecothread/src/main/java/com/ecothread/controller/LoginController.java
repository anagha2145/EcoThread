package com.ecothread.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Forces logout and shows login page — handy for quick testing
    @GetMapping("/switch")
    public String switchUser(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}