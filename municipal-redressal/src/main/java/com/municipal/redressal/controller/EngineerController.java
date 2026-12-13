package com.municipal.redressal.controller;

import com.municipal.redressal.dto.StatusUpdateDTO;
import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.service.EngineerService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/engineer")
public class EngineerController {

    private final EngineerService engineerService;
    private final UserRepository userRepo;

    public EngineerController(EngineerService engineerService, UserRepository userRepo) {
        this.engineerService = engineerService;
        this.userRepo = userRepo;
    }

    private User getCurrentUser(Principal principal) {
        return userRepo.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Logged-in user not found"));
    }

    @GetMapping("/work-orders")
    public String workOrders(Principal principal, Model model) {
        User engineer = getCurrentUser(principal);
        model.addAttribute("workOrders", engineerService.findAssignedTo(engineer));
        return "engineer/work-orders";
    }

    @GetMapping("/complaints/{id}")
    public String viewWorkOrder(@PathVariable Long id, Principal principal, Model model) {
        Complaint c = engineerService.getAssignedComplaint(id, getCurrentUser(principal));
        model.addAttribute("complaint", c);
        model.addAttribute("statusForm", new StatusUpdateDTO());
        return "engineer/update-resolution";
    }

    @PostMapping("/complaints/{id}/start")
    public String startWork(@PathVariable Long id,
                            @RequestParam(required = false) String remarks,
                            Principal principal,
                            RedirectAttributes ra) {
        try {
            engineerService.startWork(id, getCurrentUser(principal), remarks);
            ra.addFlashAttribute("success", "Work order moved to IN_PROGRESS.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/engineer/complaints/" + id;
    }

    @PostMapping(value = "/complaints/{id}/submit-for-review", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String submitForReview(@PathVariable Long id,
                                  @Valid @ModelAttribute("statusForm") StatusUpdateDTO form,
                                  BindingResult result,
                                  Principal principal,
                                  RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Completion remarks are required.");
            return "redirect:/engineer/complaints/" + id;
        }
        try {
            engineerService.submitForReview(id, getCurrentUser(principal), form.getRemarks(), form.getProofPhoto());
            ra.addFlashAttribute("success", "Work submitted for Ward Supervisor verification.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/engineer/work-orders";
    }
}
