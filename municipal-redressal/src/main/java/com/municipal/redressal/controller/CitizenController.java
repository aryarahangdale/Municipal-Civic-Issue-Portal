package com.municipal.redressal.controller;

import com.municipal.redressal.dto.ComplaintDTO;
import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.FeedbackDecision;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.repository.*;
import com.municipal.redressal.service.CitizenComplaintService;
import com.municipal.redressal.service.ReceiptPdfService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;


import com.municipal.redressal.dto.ComplaintDTO;
import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.ComplaintStatus;
import com.municipal.redressal.entity.FeedbackDecision;
import com.municipal.redressal.entity.User;

@Controller
@RequestMapping("/citizen")
public class CitizenController {

    private final CitizenComplaintService citizenService;
    private final ReceiptPdfService pdfService;
    private final UserRepository userRepo;
    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final CitizenFeedbackRepository feedbackRepo;

    public CitizenController(CitizenComplaintService citizenService,
                             ReceiptPdfService pdfService,
                             UserRepository userRepo,
                             WardRepository wardRepo,
                             CategoryRepository categoryRepo,
                             CitizenFeedbackRepository feedbackRepo) {
        this.citizenService = citizenService;
        this.pdfService = pdfService;
        this.userRepo = userRepo;
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
        this.feedbackRepo = feedbackRepo;
    }

    private User getCurrentUser(Principal principal) {
        return userRepo.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Logged-in user not found"));
    }

   
    @GetMapping("/my-tickets")
    public String myTickets(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(required = false) ComplaintStatus status,
                            @RequestParam(required = false) String keyword,
                            Principal principal,
                            Model model) {
        model.addAttribute("ticketPage", citizenService.getCitizenTickets(principal.getName(), status, keyword, page, 10));
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("keyword", keyword);
        return "citizen/my-tickets";
    }

    @GetMapping("/lodge")
    public String showLodgeForm(Model model) {
        model.addAttribute("complaintDTO", new ComplaintDTO());
        model.addAttribute("wards", wardRepo.findAll());
        model.addAttribute("categories", categoryRepo.findAll());
        return "citizen/lodge-complaint";
    }

    @PostMapping("/lodge")
    public String submitComplaint(@Valid @ModelAttribute("complaintDTO") ComplaintDTO dto,
                                  BindingResult result,
                                  Principal principal,
                                  Model model,
                                  RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("wards", wardRepo.findAll());
            model.addAttribute("categories", categoryRepo.findAll());
            return "citizen/lodge-complaint";
        }
        try {
            Complaint saved = citizenService.lodgeComplaint(dto, getCurrentUser(principal));
            ra.addFlashAttribute("success", "Complaint lodged! Ticket No: " + saved.getTicketNo());
            return "redirect:/citizen/complaints/" + saved.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/citizen/lodge";
        }
    }

    @GetMapping("/complaints/{id}")
    public String viewTimeline(@PathVariable Long id, Principal principal, Model model) {
        Complaint c = citizenService.getOwnedComplaint(id, getCurrentUser(principal));
        model.addAttribute("complaint", c);
        model.addAttribute("feedback", feedbackRepo.findByComplaintId(id).orElse(null));
        return "citizen/ticket-timeline";
    }

    @PostMapping("/complaints/{id}/feedback")
    public String submitFeedback(@PathVariable Long id,
                                 @RequestParam FeedbackDecision decision,
                                 @RequestParam(required = false) String comments,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            citizenService.submitFeedback(id, getCurrentUser(principal), decision, comments);
            ra.addFlashAttribute("success", "Thank you! Your satisfaction feedback has been recorded.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/citizen/complaints/" + id;
    }

    @GetMapping("/complaints/{id}/receipt.pdf")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable Long id, Principal principal) {
        Complaint c = citizenService.getOwnedComplaint(id, getCurrentUser(principal));
        byte[] pdfBytes = pdfService.generateReceipt(c);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + c.getTicketNo() + "-receipt.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}