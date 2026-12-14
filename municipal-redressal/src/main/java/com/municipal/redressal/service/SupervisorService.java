package com.municipal.redressal.service;

import com.municipal.redressal.entity.*;
import com.municipal.redressal.repository.CategoryRepository;
import com.municipal.redressal.repository.ComplaintRepository;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.repository.WardRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SupervisorService {

    private final ComplaintRepository complaintRepo;
    private final UserRepository userRepo;
    private final WardRepository wardRepo;
    private final CategoryRepository categoryRepo;
    private final AuditLogService auditLogService;

    public SupervisorService(ComplaintRepository complaintRepo,
                             UserRepository userRepo,
                             WardRepository wardRepo,
                             CategoryRepository categoryRepo,
                             AuditLogService auditLogService) {
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.wardRepo = wardRepo;
        this.categoryRepo = categoryRepo;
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
        double avgHours = resolvedList.isEmpty() ? 0.0 : resolvedList.stream()
                .mapToLong(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toHours())
                .average()
                .orElse(0.0);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("totalComplaints", complaintRepo.count());
        metrics.put("openCount", openCount);
        metrics.put("pendingReviewCount", pendingReviewCount);
        metrics.put("resolvedCount", resolvedCount);
        metrics.put("slaBreachCount", slaBreachCount);
        metrics.put("avgResolutionHours", Math.round(avgHours * 10.0) / 10.0);
        metrics.put("categoryBreakdown", complaintRepo.countComplaintsByCategory());
        return metrics;
    }

    public List<Complaint> getFilteredQueue(ComplaintStatus status, Long wardId, Long categoryId, boolean overdueOnly) {
        return complaintRepo.findFilteredQueue(status, wardId, categoryId, overdueOnly, LocalDateTime.now());
    }

    public Complaint getComplaintById(Long id) {
        return complaintRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Complaint not found: " + id));
    }

    @Transactional
    public void assignEngineer(Long complaintId, Long engineerId, Priority priority, User supervisor) {
        requireSupervisor(supervisor);
        Complaint c = getComplaintById(complaintId);

        if (c.getStatus() != ComplaintStatus.SUBMITTED && c.getStatus() != ComplaintStatus.REOPENED) {
            throw new IllegalStateException("Engineer can only be assigned when ticket is SUBMITTED or REOPENED.");
        }

        User engineer = userRepo.findById(engineerId)
                .orElseThrow(() -> new IllegalArgumentException("Engineer not found."));
        if (engineer.getRole() != Role.ENGINEER) {
            throw new IllegalArgumentException("Selected user is not a Field Engineer.");
        }

        ComplaintStatus old = c.getStatus();
        c.setEngineer(engineer);
        c.setPriority(priority);
        c.setStatus(ComplaintStatus.ASSIGNED);
        complaintRepo.save(c);

        auditLogService.record(c, supervisor, old, ComplaintStatus.ASSIGNED,
                "Assigned to engineer " + engineer.getFullName() + " with priority " + priority, null);
    }

    @Transactional
    public void approveResolution(Long complaintId, String remarks, User supervisor) {
        requireSupervisor(supervisor);
        Complaint c = getComplaintById(complaintId);

        if (c.getStatus() != ComplaintStatus.PENDING_SUPERVISOR_REVIEW) {
            throw new IllegalStateException("Only tickets in PENDING_SUPERVISOR_REVIEW can be approved.");
        }

        ComplaintStatus old = c.getStatus();
        c.setStatus(ComplaintStatus.RESOLVED);
        c.setResolvedAt(LocalDateTime.now());
        complaintRepo.save(c);

        auditLogService.record(c, supervisor, old, ComplaintStatus.RESOLVED,
                (remarks == null || remarks.isBlank()) ? "Resolution verified and approved by supervisor." : remarks.trim(), null);
    }

    @Transactional
    public void rejectResolution(Long complaintId, String remarks, User supervisor) {
        requireSupervisor(supervisor);
        Complaint c = getComplaintById(complaintId);

        if (c.getStatus() != ComplaintStatus.PENDING_SUPERVISOR_REVIEW) {
            throw new IllegalStateException("Only tickets in PENDING_SUPERVISOR_REVIEW can be rejected.");
        }

        ComplaintStatus old = c.getStatus();
        c.setStatus(ComplaintStatus.NOT_RESOLVED);
        complaintRepo.save(c);

        auditLogService.record(c, supervisor, old, ComplaintStatus.NOT_RESOLVED,
                (remarks == null || remarks.isBlank()) ? "Marked NOT_RESOLVED by supervisor." : remarks.trim(), null);
    }

    @Transactional
    public void reopenComplaint(Long complaintId, String remarks, User supervisor) {
        requireSupervisor(supervisor);
        Complaint c = getComplaintById(complaintId);

        if (c.getStatus() != ComplaintStatus.PENDING_SUPERVISOR_REVIEW && c.getStatus() != ComplaintStatus.NOT_RESOLVED) {
            throw new IllegalStateException("Only PENDING_SUPERVISOR_REVIEW or NOT_RESOLVED tickets can be reopened.");
        }

        ComplaintStatus old = c.getStatus();
        c.setStatus(ComplaintStatus.REOPENED);
        complaintRepo.save(c);

        auditLogService.record(c, supervisor, old, ComplaintStatus.REOPENED,
                (remarks == null || remarks.isBlank()) ? "Complaint reopened for further field action." : remarks.trim(), null);
    }

    @Transactional
    public void closeComplaint(Long complaintId, String remarks, User supervisor) {
        requireSupervisor(supervisor);
        Complaint c = getComplaintById(complaintId);

        if (c.getStatus() != ComplaintStatus.RESOLVED && c.getStatus() != ComplaintStatus.PENDING_SUPERVISOR_REVIEW) {
            throw new IllegalStateException("Ticket must be RESOLVED or PENDING_SUPERVISOR_REVIEW to close.");
        }

        ComplaintStatus old = c.getStatus();
        c.setStatus(ComplaintStatus.CLOSED);
        if (c.getResolvedAt() == null) {
            c.setResolvedAt(LocalDateTime.now());
        }
        complaintRepo.save(c);

        auditLogService.record(c, supervisor, old, ComplaintStatus.CLOSED,
                (remarks == null || remarks.isBlank()) ? "Ticket closed by supervisor." : remarks.trim(), null);
    }

    @Transactional
    public void updateComplaintDetails(Long complaintId,
                                       Long wardId,
                                       Long categoryId,
                                       String landmark,
                                       String description,
                                       Priority priority,
                                       User supervisor) {
        requireSupervisor(supervisor);
        Complaint c = getComplaintById(complaintId);

        Ward ward = wardRepo.findById(wardId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ward selected."));
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category selected."));

        c.setWard(ward);
        c.setCategory(category);
        c.setLandmark(landmark.trim());
        c.setDescription(description.trim());
        c.setPriority(priority);
        complaintRepo.save(c);

        auditLogService.record(c, supervisor, c.getStatus(), c.getStatus(),
                "Complaint details updated by supervisor.", null);
    }

    @Transactional
    public void deleteComplaint(Long complaintId, User supervisor) {
        requireSupervisor(supervisor);
        if (!complaintRepo.existsById(complaintId)) {
            throw new IllegalArgumentException("Complaint not found: " + complaintId);
        }
        complaintRepo.deleteById(complaintId);
    }

    private void requireSupervisor(User user) {
        if (user == null || user.getRole() != Role.SUPERVISOR) {
            throw new AccessDeniedException("Only Ward Supervisors can perform this action.");
        }
    }
}