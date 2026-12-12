package com.municipal.redressal.service;

import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.ComplaintAuditLog;
import com.municipal.redressal.entity.ComplaintStatus;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.repository.ComplaintAuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final ComplaintAuditLogRepository logRepo;

    public AuditLogService(ComplaintAuditLogRepository logRepo) {
        this.logRepo = logRepo;
    }

    public void record(Complaint complaint, User actor,
                       ComplaintStatus oldStatus, ComplaintStatus newStatus,
                       String remarks, String proofPath) {
        ComplaintAuditLog log = new ComplaintAuditLog();
        log.setComplaint(complaint);
        log.setChangedBy(actor);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setRemarks(remarks);
        log.setProofImagePath(proofPath);
        log.setChangedAt(LocalDateTime.now());
        logRepo.save(log);
    }
}