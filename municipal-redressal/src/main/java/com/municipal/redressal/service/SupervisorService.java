package com.municipal.redressal.service;

import com.municipal.redressal.entity.*;
import com.municipal.redressal.repository.ComplaintRepository;
import com.municipal.redressal.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SupervisorService {

    private final ComplaintRepository complaintRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    public SupervisorService(ComplaintRepository complaintRepo,
                             UserRepository userRepo,
                             AuditLogService auditLogService) {
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
    }

    public Map<String, Object> getDashboardMetrics() {
        LocalDateTime now = LocalDateTime.now();
        long openCount = complaintRepo.countByStatusNotIn(List.of(ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED));
        long pendingReviewCount = complaintRepo.countByStatus(ComplaintStatus.PENDING_SUPERVISOR_REVIEW);
        long resolvedCount = complaintRepo.countByStatus(ComplaintStatus.RESOLVED)
                + complaintRepo.countByStatus(ComplaintStatus.CLOSED);
        long slaBreachCount = complaintRepo.countOverdueUnresolved(now);

        List<Complaint> resolvedList = complaintRepo.findAll().stream()
                .filter(c -> c.getResolvedAt() != null && c.getCreatedAt() != null)
                .toList();

        double avgResolutionHours = resolvedList.isEmpty() ? 0.0 :
                resolvedList.stream()
                        .mapToLong(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toHours())
                        .average()
                        .orElse(0.0);

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalComplaints", complaintRepo.count());
        metrics.put("escalatedCount", slaBreachCount);
        metrics.put("openCount", openCount);
        metrics.put("pendingReviewCount", pendingReviewCount);
        metrics.put("resolvedCount", resolvedCount);
        metrics.put("slaBreachCount", slaBreachCount);
        metrics.put("avgResolutionHours", String.format("%.1f", avgResolutionHours));
        metrics.put("categoryCounts", complaintRepo.countComplaintsByCategory());
        return metrics;
    }

    public List<Complaint> getFilteredComplaints(ComplaintStatus status, Long wardId, Long categoryId, boolean overdueOnly) {
        return complaintRepo.findFilteredQueue(status, wardId, categoryId, overdueOnly, LocalDateTime.now());
    }

    public Complaint getComplaintById(Long id) {
        return complaintRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Complaint not found: " + id));
    }

    public List<User> getAvailableEngineers() {
        return userRepo.findByRole(Role.ENGINEER);
    }

    @Transactional
    public void assignEngineer(Long complaintId, Long engineerId, Priority priority,
                               User supervisor, String remarks) {
        requireSupervisor(supervisor);
        Complaint complaint = getComplaintById(complaintId);

        if (complaint.getStatus() != ComplaintStatus.SUBMITTED && complaint.getStatus() != ComplaintStatus.REOPENED) {
            throw new IllegalStateException("Engineer can only be assigned when status is SUBMITTED or REOPENED.");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Please select a priority.");
        }
        User engineer = userRepo.findById(engineerId)
                .filter(u -> u.getRole() == Role.ENGINEER)
                .orElseThrow(() -> new IllegalArgumentException("Valid Field Engineer is required."));

        ComplaintStatus oldStatus = complaint.getStatus();
        complaint.setEngineer(engineer);
        complaint.setPriority(complaint.isEscalated() ? Priority.CRITICAL : priority);
        complaint.setStatus(ComplaintStatus.ASSIGNED);
        complaintRepo.save(complaint);

        String note = (remarks != null && !remarks.isBlank())
                ? remarks
                : "Assigned to engineer " + engineer.getFullName();
        auditLogService.record(complaint, supervisor, oldStatus, ComplaintStatus.ASSIGNED, note, null);
    }

    @Transactional
    public void approveResolution(Long complaintId, User supervisor, String remarks) {
        requireSupervisor(supervisor);
        Complaint complaint = getComplaintById(complaintId);

        if (complaint.getStatus() != ComplaintStatus.PENDING_SUPERVISOR_REVIEW) {
            throw new IllegalStateException("Only tickets in PENDING_SUPERVISOR_REVIEW can be approved.");
        }

        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setResolvedAt(LocalDateTime.now());
        complaintRepo.save(complaint);

        String note = (remarks != null && !remarks.isBlank()) ? remarks : "Supervisor verified repair and approved resolution.";
        auditLogService.record(complaint, supervisor, ComplaintStatus.PENDING_SUPERVISOR_REVIEW, ComplaintStatus.RESOLVED, note, null);
    }

    @Transactional
    public void rejectResolution(Long complaintId, User supervisor, String reason) {
        requireSupervisor(supervisor);
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason is mandatory when marking a ticket NOT_RESOLVED.");
        }
        Complaint complaint = getComplaintById(complaintId);

        if (complaint.getStatus() != ComplaintStatus.PENDING_SUPERVISOR_REVIEW) {
            throw new IllegalStateException("Only tickets in PENDING_SUPERVISOR_REVIEW can be rejected.");
        }

        complaint.setStatus(ComplaintStatus.NOT_RESOLVED);
        complaintRepo.save(complaint);

        auditLogService.record(complaint, supervisor, ComplaintStatus.PENDING_SUPERVISOR_REVIEW, ComplaintStatus.NOT_RESOLVED, reason.trim(), null);
    }

    @Transactional
    public void closeComplaint(Long complaintId, User supervisor, String remarks) {
        requireSupervisor(supervisor);
        Complaint complaint = getComplaintById(complaintId);

        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new IllegalStateException("Only RESOLVED tickets can be closed.");
        }

        complaint.setStatus(ComplaintStatus.CLOSED);
        complaintRepo.save(complaint);

        String note = (remarks != null && !remarks.isBlank()) ? remarks : "Complaint closed by supervisor.";
        auditLogService.record(complaint, supervisor, ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, note, null);
    }

    @Transactional
    public void reopenComplaint(Long complaintId, User supervisor, String reason) {
        requireSupervisor(supervisor);
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A reopen reason is mandatory.");
        }
        Complaint complaint = getComplaintById(complaintId);

        if (complaint.getStatus() != ComplaintStatus.RESOLVED && complaint.getStatus() != ComplaintStatus.CLOSED) {
            throw new IllegalStateException("Only RESOLVED or CLOSED tickets can be reopened.");
        }

        ComplaintStatus oldStatus = complaint.getStatus();
        complaint.setStatus(ComplaintStatus.REOPENED);
        complaint.setResolvedAt(null);
        complaintRepo.save(complaint);

        auditLogService.record(complaint, supervisor, oldStatus, ComplaintStatus.REOPENED, reason.trim(), null);
    }

    private void requireSupervisor(User user) {
        if (user == null || user.getRole() != Role.SUPERVISOR) {
            throw new AccessDeniedException("Only a Ward Supervisor can perform this action.");
        }
    }
}