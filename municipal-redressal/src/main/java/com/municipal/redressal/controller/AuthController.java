package com.municipal.redressal.controller;

import com.municipal.redressal.entity.Role;
import com.municipal.redressal.repository.WardRepository;
import com.municipal.redressal.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final WardRepository wardRepo;

    public AuthController(UserService userService, WardRepository wardRepo) {
        this.userService = userService;
        this.wardRepo = wardRepo;
    }

    @GetMapping("/")
    public String homeRedirect(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return "redirect:/login";
        }
        boolean isSupervisor = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPERVISOR"));
        if (isSupervisor) {
            return "redirect:/supervisor/dashboard";
        }
        boolean isEngineer = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ENGINEER"));
        if (isEngineer) {
            return "redirect:/engineer/work-orders";
        }
        return "redirect:/citizen/my-tickets";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("wards", wardRepo.findAll());
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("wards", wardRepo.findAll());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam(required = false) String fullName,
                               @RequestParam(required = false) String email,
                               @RequestParam(required = false) String phone,
                               @RequestParam(required = false) String password,
                               @RequestParam(required = false) Role role,
                               @RequestParam(required = false) Long wardId,
                               Model model,
                               RedirectAttributes ra) {
        String error = validateRegistration(fullName, email, phone, password, role, wardId);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("wards", wardRepo.findAll());
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            model.addAttribute("selectedRole", role != null ? role.name() : "");
            model.addAttribute("selectedWardId", wardId);
            return "register";
        }

        try {
            userService.registerUser(fullName.trim(), email.trim().toLowerCase(), phone.trim(), password, role, wardId);
            ra.addFlashAttribute("success", "Registration successful! Please log in.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("wards", wardRepo.findAll());
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            model.addAttribute("selectedRole", role != null ? role.name() : "");
            model.addAttribute("selectedWardId", wardId);
            return "register";
        }
    }

    private String validateRegistration(String fullName, String email, String phone,
                                        String password, Role role, Long wardId) {
        if (fullName == null || fullName.trim().length() < 3) {
            return "Full Name is required (minimum 3 characters).";
        }
        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Please enter a valid Email ID.";
        }
        if (phone == null || !phone.trim().matches("^\\d{10}$")) {
            return "Mobile number must be strictly 10 digits (0-9).";
        }
        if (password == null || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+=\\-]).{8,}$")) {
            return "Password must be at least 8 characters and include 1 uppercase, 1 lowercase, 1 number, and 1 special character.";
        }
        if (role == null) {
            return "Register As (Role) is mandatory.";
        }
        if (wardId == null) {
            return "Assigned Ward is mandatory.";
        }
        return null;
    }
}