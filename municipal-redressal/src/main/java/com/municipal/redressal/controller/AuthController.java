package com.municipal.redressal.controller;

import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        User user = userService.findByEmail(auth.getName());
        if (user.getRole() == Role.SUPERVISOR) return "redirect:/supervisor/dashboard";
        if (user.getRole() == Role.ENGINEER) return "redirect:/engineer/work-orders";
        return "redirect:/citizen/my-tickets";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName,
                           @RequestParam String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam String password,
                           Model model) {
        try {
            userService.registerCitizen(fullName, email, phone, password);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }
}