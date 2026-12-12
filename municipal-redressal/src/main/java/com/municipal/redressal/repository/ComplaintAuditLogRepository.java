package com.municipal.redressal.repository;

import com.municipal.redressal.entity.ComplaintAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintAuditLogRepository extends JpaRepository<ComplaintAuditLog, Long> {
    List<ComplaintAuditLog> findByComplaintIdOrderByChangedAtAsc(Long complaintId);
}