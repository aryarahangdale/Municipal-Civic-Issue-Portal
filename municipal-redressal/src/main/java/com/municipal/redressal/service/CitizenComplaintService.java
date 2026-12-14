package com.municipal.redressal.service;

import com.municipal.redressal.dto.ComplaintDTO;
import com.municipal.redressal.entity.*;
import com.municipal.redressal.repository.CategoryRepository;
import com.municipal.redressal.repository.CitizenFeedbackRepository;
import com.municipal.redressal.repository.ComplaintRepository;
import com.municipal.redressal.repository.WardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.UUID;

@Service
public class CitizenComplaintService {

    private final ComplaintRepository complaintRepo;
    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final CitizenFeedbackRepository feedbackRepo;
    private final FileUploadService fileUploadService;
    private final AuditLogService auditLogService;

    public CitizenComplaintService(ComplaintRepository complaintRepo,
                                   WardRepository wardRepo,
                                   CategoryRepository categoryRepo,
                                   CitizenFeedbackRepository feedbackRepo,
                                   FileUploadService fileUploadService,
                                   AuditLogService auditLogService) {
        this.complaintRepo = complaintRepo;
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
        this.feedbackRepo = feedbackRepo;
        this.fileUploadService = fileUploadService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Complaint lodgeComplaint(ComplaintDTO dto, User citizen) {
        if (citizen == null || citizen.getRole() != Role.CITIZEN) {
            throw new AccessDeniedException("Only citizens can lodge complaints.");
        }

        Ward ward = wardRepo.findById(dto.getWardId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid ward selected."));
        Category category = categoryRepo.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid category selected."));

        if (complaintRepo.existsOpenCitizenDuplicate(
                citizen.getId(), ward.getId(), category.getId(), dto.getLandmark())) {
            throw new IllegalStateException(
                    "Duplicate complaint blocked: You already have an active ticket (SUBMITTED, ASSIGNED, or IN_PROGRESS) for this Ward, Category, and Landmark.");
        }

        String photoPath = null;
        if (dto.getPhoto() != null && !dto.getPhoto().isEmpty()) {
            photoPath = fileUploadService.storeImage(dto.getPhoto());
        }

        LocalDateTime now = LocalDateTime.now();
        String ticketNo = "TKT-" + Year.now().getValue() + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Complaint c = new Complaint();
        c.setTicketNo(ticketNo);
        c.setCitizen(citizen);
        c.setWard(ward);
        c.setCategory(category);
        c.setLandmark(dto.getLandmark().trim());
        c.setDescription(dto.getDescription().trim());
        c.setInitialPhotoPath(photoPath);
        c.setStatus(ComplaintStatus.SUBMITTED);
        c.setCreatedAt(now);
        c.setSlaDeadline(now.plusHours(category.getDefaultSlaHours()));
        c.setEscalated(false);

        Complaint saved = complaintRepo.save(c);

        auditLogService.record(saved, citizen, null, ComplaintStatus.SUBMITTED,
                "Complaint submitted by citizen.", photoPath);

        return saved;
    }

    public Page<Complaint> getCitizenTickets(String email, ComplaintStatus status, String keyword, int page, int size) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return complaintRepo.searchCitizenTickets(email, status, cleanKeyword, PageRequest.of(page, size));
    }

    public Complaint getOwnedComplaint(Long complaintId, User citizen) {
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new IllegalArgumentException("Complaint not found."));
        if (citizen == null || !c.getCitizen().getId().equals(citizen.getId())) {
            throw new AccessDeniedException("You do not have permission to view this complaint.");
        }
        return c;
    }

    @Transactional
    public void submitFeedback(Long complaintId, User citizen, FeedbackDecision decision, String comments) {
        Complaint c = getOwnedComplaint(complaintId, citizen);
        if (c.getStatus() != ComplaintStatus.RESOLVED && c.getStatus() != ComplaintStatus.CLOSED) {
            throw new IllegalStateException("Feedback can only be submitted after resolution.");
        }
        if (feedbackRepo.findByComplaintId(complaintId).isPresent()) {
            throw new IllegalStateException("Feedback has already been submitted for this ticket.");
        }

        CitizenFeedback fb = new CitizenFeedback();
        fb.setComplaint(c);
        fb.setDecision(decision);
        fb.setComments(comments != null ? comments.trim() : null);
        fb.setSubmittedAt(LocalDateTime.now());
        feedbackRepo.save(fb);
    }
}