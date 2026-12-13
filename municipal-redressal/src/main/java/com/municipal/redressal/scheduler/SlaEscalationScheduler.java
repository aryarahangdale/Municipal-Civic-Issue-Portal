package com.municipal.redressal.scheduler;

import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.Priority;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.repository.ComplaintRepository;
import com.municipal.redressal.repository.UserRepository;
import com.municipal.redressal.service.AuditLogService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SlaEscalationScheduler {

    private final ComplaintRepository complaintRepo;
    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    public SlaEscalationScheduler(ComplaintRepository complaintRepo,
                                  UserRepository userRepo,
                                  AuditLogService auditLogService) {
        this.complaintRepo = complaintRepo;
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
    }

    @Scheduled(fixedRate = 900000)
    @Transactional
    public void escalateBreachedTickets() {
        List<Complaint> overdue = complaintRepo.findOverdueUnresolved(LocalDateTime.now());
        if (overdue.isEmpty()) return;

        User systemActor = userRepo.findByEmail("system@local").orElse(null);
        if (systemActor == null) return;

        for (Complaint c : overdue) {
            if (!c.isEscalated()) {
                c.setEscalated(true);
                c.setPriority(Priority.CRITICAL);
                complaintRepo.save(c);
                auditLogService.record(c, systemActor, c.getStatus(), c.getStatus(),
                        "SLA breached; priority escalated to CRITICAL.", null);
            }
        }
    }
}
