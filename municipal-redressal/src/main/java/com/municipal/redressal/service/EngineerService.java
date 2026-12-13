
package com.municipal.redressal.service;

import com.municipal.redressal.entity.*;
import com.municipal.redressal.repository.ComplaintRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class EngineerService {

    private final ComplaintRepository complaintRepo;
    private final FileUploadService fileUploadService;
    private final AuditLogService auditLogService;

    public EngineerService(ComplaintRepository complaintRepo,
                           FileUploadService fileUploadService,
                           AuditLogService auditLogService) {
        this.complaintRepo = complaintRepo;
        this.fileUploadService = fileUploadService;
        this.auditLogService = auditLogService;
    }

    public List<Complaint> findAssignedTo(User engineer) {
        requireEngineer(engineer);
        return complaintRepo.findByEngineerIdOrderByIdDesc(engineer.getId());
    }

    public Complaint getAssignedComplaint(Long complaintId, User engineer) {
        requireEngineer(engineer);
        Complaint c = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new IllegalArgumentException("Complaint not found: " + complaintId));
        if (c.getEngineer() == null || !c.getEngineer().getId().equals(engineer.getId())) {
            throw new AccessDeniedException("This ticket is not assigned to you.");
        }
        return c;
    }

    @Transactional
    public void startWork(Long complaintId, User engineer, String remarks) {
        Complaint c = getAssignedComplaint(complaintId, engineer);
        if (c.getStatus() != ComplaintStatus.ASSIGNED && c.getStatus() != ComplaintStatus.NOT_RESOLVED) {
            throw new IllegalStateException("Work can only be started when status is ASSIGNED or NOT_RESOLVED.");
        }

        ComplaintStatus oldStatus = c.getStatus();
        c.setStatus(ComplaintStatus.IN_PROGRESS);
        complaintRepo.save(c);

        String note = (remarks != null && !remarks.isBlank()) ? remarks.trim() : "Engineer started field work.";
        auditLogService.record(c, engineer, oldStatus, ComplaintStatus.IN_PROGRESS, note, null);
    }

    @Transactional
    public void submitForReview(Long complaintId, User engineer, String remarks, MultipartFile proofPhoto) {
        Complaint c = getAssignedComplaint(complaintId, engineer);
        if (c.getStatus() != ComplaintStatus.IN_PROGRESS) {
            throw new IllegalStateException("Ticket must be IN_PROGRESS before submitting for supervisor review.");
        }
        if (proofPhoto == null || proofPhoto.isEmpty()) {
            throw new IllegalArgumentException("After-repair proof photo is required to submit for review.");
        }

        String proofPath = fileUploadService.storeImage(proofPhoto);
        c.setStatus(ComplaintStatus.PENDING_SUPERVISOR_REVIEW);
        complaintRepo.save(c);

        auditLogService.record(c, engineer, ComplaintStatus.IN_PROGRESS,
                ComplaintStatus.PENDING_SUPERVISOR_REVIEW, remarks.trim(), proofPath);
    }

    private void requireEngineer(User user) {
        if (user == null || user.getRole() != Role.ENGINEER) {
            throw new AccessDeniedException("Only a Field Engineer can perform this action.");
        }
    }
}
