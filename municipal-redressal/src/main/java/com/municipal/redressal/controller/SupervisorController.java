package com.municipal.redressal.controller;

import com.municipal.redressal.dto.SupervisorDecisionDTO;
import com.municipal.redressal.entity.*;
import com.municipal.redressal.repository.CategoryRepository;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.repository.WardRepository;
import com.municipal.redressal.service.SupervisorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping("/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final UserRepository userRepo;
    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;

    public SupervisorController(SupervisorService supervisorService,
                                UserRepository userRepo,
                                WardRepository wardRepo,
                                CategoryRepository categoryRepo) {
        this.supervisorService = supervisorService;
        this.userRepo = userRepo;
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
    }

    private User getCurrentUser(Principal principal) {
        return userRepo.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Logged-in user not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) ComplaintStatus status,
                            @RequestParam(required = false) Long wardId,
                            @RequestParam(required = false) Long categoryId,
                            Model model) {
        Map<String, Object> metrics = supervisorService.getDashboardMetrics();
        model.addAllAttributes(metrics);
        model.addAttribute("escalatedCount", metrics.get("slaBreachCount"));

        model.addAttribute("complaints", supervisorService.getFilteredQueue(status, wardId, categoryId, false));
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("wards", wardRepo.findAll());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedWardId", wardId);
        model.addAttribute("selectedCategoryId", categoryId);
        return "supervisor/dashboard";
    }

    @GetMapping("/complaints")
    public String complaintQueue(@RequestParam(required = false) ComplaintStatus status,
                                 @RequestParam(required = false) Long wardId,
                                 @RequestParam(required = false) Long categoryId,
                                 @RequestParam(defaultValue = "false") boolean overdueOnly,
                                 Model model) {
        model.addAttribute("complaints", supervisorService.getFilteredQueue(status, wardId, categoryId, overdueOnly));
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("wards", wardRepo.findAll());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedWardId", wardId);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("overdueOnly", overdueOnly);
        return "supervisor/complaint-queue";
    }

    @GetMapping("/complaints/{id}")
    public String complaintDetail(@PathVariable Long id, Model model) {
        model.addAttribute("complaint", supervisorService.getComplaintById(id));
        model.addAttribute("engineers", userRepo.findByRole(Role.ENGINEER));
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("wards", wardRepo.findAll());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("decisionDTO", new SupervisorDecisionDTO());
        return "supervisor/complaint-detail";
    }

    @PostMapping("/complaints/{id}/assign")
    public String assignEngineer(@PathVariable Long id,
                                 @RequestParam Long engineerId,
                                 @RequestParam Priority priority,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            supervisorService.assignEngineer(id, engineerId, priority, getCurrentUser(principal));
            ra.addFlashAttribute("success", "Engineer assigned and priority set.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/decision")
    public String finalDecision(@PathVariable Long id,
                                @Valid @ModelAttribute("decisionDTO") SupervisorDecisionDTO dto,
                                BindingResult result,
                                Principal principal,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Please select a valid decision and enter remarks.");
            return "redirect:/supervisor/complaints/" + id;
        }
        try {
            User sup = getCurrentUser(principal);
            switch (dto.getDecision()) {
                case RESOLVED -> supervisorService.approveResolution(id, dto.getRemarks(), sup);
                case NOT_RESOLVED -> supervisorService.rejectResolution(id, dto.getRemarks(), sup);
                case REOPENED -> supervisorService.reopenComplaint(id, dto.getRemarks(), sup);
                case CLOSED -> supervisorService.closeComplaint(id, dto.getRemarks(), sup);
                default -> throw new IllegalArgumentException("Unsupported supervisor decision.");
            }
            ra.addFlashAttribute("success", "Final decision recorded.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/edit")
    public String editComplaint(@PathVariable Long id,
                                @RequestParam Long wardId,
                                @RequestParam Long categoryId,
                                @RequestParam String landmark,
                                @RequestParam String description,
                                @RequestParam(required = false) Priority priority,
                                Principal principal,
                                RedirectAttributes ra) {
        try {
            supervisorService.updateComplaintDetails(id, wardId, categoryId, landmark, description, priority, getCurrentUser(principal));
            ra.addFlashAttribute("success", "Complaint entry updated successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/delete")
    public String deleteComplaint(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            supervisorService.deleteComplaint(id, getCurrentUser(principal));
            ra.addFlashAttribute("success", "Complaint entry deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Could not delete complaint: " + e.getMessage());
        }
        return "redirect:/supervisor/dashboard";
    }
}