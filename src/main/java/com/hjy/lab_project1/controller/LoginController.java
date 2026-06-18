package com.hjy.lab_project1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "redirect:/login.html";  // 重定向到静态资源
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/dashboard.html";  // 重定向到静态资源
    }
}