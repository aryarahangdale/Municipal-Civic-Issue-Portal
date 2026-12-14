package com.municipal.redressal.controller;

import com.municipal.redressal.entity.Category;
import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.Ward;
import com.municipal.redressal.service.MasterDataService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/supervisor")
public class MasterDataController {

    private final MasterDataService masterService;

    public MasterDataController(MasterDataService masterService) {
        this.masterService = masterService;
    }

    // --- ENTITY 1: WARD CRUD ---
    @GetMapping("/wards")
    public String listWards(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("wards", masterService.getAllWards());
        model.addAttribute("wardForm", editId != null ? masterService.getWardById(editId) : new Ward());
        return "supervisor/wards";
    }

    @PostMapping("/wards/save")
    public String saveWard(@Valid @ModelAttribute("wardForm") Ward ward,
                           BindingResult result,
                           Model model,
                           RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("wards", masterService.getAllWards());
            return "supervisor/wards";
        }
        try {
            masterService.saveWard(ward);
            ra.addFlashAttribute("success", "Ward saved successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Could not save ward (check duplicate ward code).");
        }
        return "redirect:/supervisor/wards";
    }

    @PostMapping("/wards/{id}/delete")
    public String deleteWard(@PathVariable Long id, RedirectAttributes ra) {
        try {
            masterService.deleteWard(id);
            ra.addFlashAttribute("success", "Ward deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete ward referenced by existing complaints or users.");
        }
        return "redirect:/supervisor/wards";
    }

    // --- ENTITY 2: CATEGORY CRUD ---
    @GetMapping("/categories")
    public String listCategories(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("categories", masterService.getAllCategories());
        model.addAttribute("categoryForm", editId != null ? masterService.getCategoryById(editId) : new Category());
        return "supervisor/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@Valid @ModelAttribute("categoryForm") Category category,
                               BindingResult result,
                               Model model,
                               RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", masterService.getAllCategories());
            return "supervisor/categories";
        }
        try {
            masterService.saveCategory(category);
            ra.addFlashAttribute("success", "Category saved successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Could not save category (check duplicate name).");
        }
        return "redirect:/supervisor/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        try {
            masterService.deleteCategory(id);
            ra.addFlashAttribute("success", "Category deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete category referenced by existing complaints.");
        }
        return "redirect:/supervisor/categories";
    }

    // --- ENTITY 3: STAFF (SUPERVISOR & ENGINEER) CRUD ---
    @GetMapping("/staff")
    public String listStaff(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("staffList", masterService.getStaffUsers());
        model.addAttribute("wards", masterService.getAllWards());
        if (editId != null) {
            model.addAttribute("staffForm", masterService.getStaffById(editId));
        }
        return "supervisor/staff";
    }

    @PostMapping("/staff/save")
    public String saveStaff(@RequestParam(required = false) Long id,
                            @RequestParam String fullName,
                            @RequestParam String email,
                            @RequestParam(required = false) String phone,
                            @RequestParam(required = false) String password,
                            @RequestParam Role role,
                            @RequestParam(required = false) Long wardId,
                            RedirectAttributes ra) {
        try {
            masterService.saveStaffUser(id, fullName, email, phone, password, role, wardId);
            ra.addFlashAttribute("success", (id != null ? "Updated " : "Created ") + role + " account successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/staff";
    }

    @PostMapping("/staff/{id}/delete")
    public String deleteStaff(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            masterService.deleteStaffUser(id, principal.getName());
            ra.addFlashAttribute("success", "Staff account deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete staff account (may be assigned to complaints or audit logs).");
        }
        return "redirect:/supervisor/staff";
    }
}