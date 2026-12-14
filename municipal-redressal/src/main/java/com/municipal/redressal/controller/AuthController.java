package com.municipal.redressal.controller;

import com.municipal.redressal.dto.RegisterDTO;
import com.municipal.redressal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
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
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerDTO") RegisterDTO dto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerCitizen(
                    dto.getFullName().trim(),
                    dto.getEmail().trim().toLowerCase(),
                    dto.getPhone() != null ? dto.getPhone().trim() : "",
                    dto.getPassword()
            );
            ra.addFlashAttribute("success", "Registration successful! Please log in.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}