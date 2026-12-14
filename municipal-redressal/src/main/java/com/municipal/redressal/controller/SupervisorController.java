package com.municipal.redressal.controller;

import com.municipal.redressal.dto.SupervisorDecisionDTO;
import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.ComplaintStatus;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.repository.CategoryRepository;
import com.municipal.redressal.repository.CitizenFeedbackRepository;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.repository.WardRepository;
import com.municipal.redressal.service.SupervisorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/supervisor")
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final UserRepository userRepo;
    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final CitizenFeedbackRepository feedbackRepo;

    public SupervisorController(SupervisorService supervisorService,
                                UserRepository userRepo,
                                WardRepository wardRepo,
                                CategoryRepository categoryRepo,
                                CitizenFeedbackRepository feedbackRepo) {
        this.supervisorService = supervisorService;
        this.userRepo = userRepo;
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
        this.feedbackRepo = feedbackRepo;
    }

    private User getCurrentUser(Principal principal) {
        return userRepo.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Logged-in user not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) ComplaintStatus status,
                            @RequestParam(required = false) Long wardId,
                            @RequestParam(required = false) Long categoryId,
                            @RequestParam(defaultValue = "false") boolean overdueOnly,
                            Model model) {
        model.addAllAttributes(supervisorService.getDashboardMetrics());
        model.addAttribute("complaints", supervisorService.getFilteredComplaints(status, wardId, categoryId, overdueOnly));
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("wards", wardRepo.findAll());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedWardId", wardId);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("overdueOnly", overdueOnly);
        return "supervisor/dashboard";
    }

    @GetMapping("/complaints")
    public String complaintQueue(@RequestParam(required = false) ComplaintStatus status,
                                 @RequestParam(required = false) Long wardId,
                                 @RequestParam(required = false) Long categoryId,
                                 @RequestParam(defaultValue = "false") boolean overdueOnly,
                                 Model model) {
        model.addAttribute("complaints", supervisorService.getFilteredComplaints(status, wardId, categoryId, overdueOnly));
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
        Complaint complaint = supervisorService.getComplaintById(id);
        model.addAttribute("complaint", complaint);
        model.addAttribute("engineers", supervisorService.getAvailableEngineers());
        model.addAttribute("feedback", feedbackRepo.findByComplaintId(id).orElse(null));
        model.addAttribute("decisionForm", new SupervisorDecisionDTO());
        return "supervisor/complaint-detail";
    }

    @PostMapping("/complaints/{id}/assign")
    public String assignEngineer(@PathVariable Long id,
                                 @ModelAttribute SupervisorDecisionDTO form,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            supervisorService.assignEngineer(id, form.getEngineerId(), form.getPriority(),
                    getCurrentUser(principal), form.getRemarks());
            ra.addFlashAttribute("success", "Engineer assigned successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/approve")
    public String approveResolution(@PathVariable Long id,
                                    @ModelAttribute SupervisorDecisionDTO form,
                                    Principal principal,
                                    RedirectAttributes ra) {
        try {
            supervisorService.approveResolution(id, getCurrentUser(principal), form.getRemarks());
            ra.addFlashAttribute("success", "Resolution approved. Ticket marked RESOLVED.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/reject")
    public String rejectResolution(@PathVariable Long id,
                                   @ModelAttribute SupervisorDecisionDTO form,
                                   Principal principal,
                                   RedirectAttributes ra) {
        try {
            supervisorService.rejectResolution(id, getCurrentUser(principal), form.getRemarks());
            ra.addFlashAttribute("success", "Work rejected and returned to engineer as NOT_RESOLVED.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/close")
    public String closeComplaint(@PathVariable Long id,
                                 @ModelAttribute SupervisorDecisionDTO form,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            supervisorService.closeComplaint(id, getCurrentUser(principal), form.getRemarks());
            ra.addFlashAttribute("success", "Complaint closed.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/reopen")
    public String reopenComplaint(@PathVariable Long id,
                                  @ModelAttribute SupervisorDecisionDTO form,
                                  Principal principal,
                                  RedirectAttributes ra) {
        try {
            supervisorService.reopenComplaint(id, getCurrentUser(principal), form.getRemarks());
            ra.addFlashAttribute("success", "Complaint reopened.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/complaints/" + id;
    }
}