package com.municipal.redressal.service;

import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.ComplaintStatus;
import com.municipal.redressal.entity.Role;
import com.municipal.redressal.entity.User;
import com.municipal.redressal.repository.ComplaintRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;

    public ComplaintService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    public Complaint getById(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Complaint not found: " + id));
    }

    public void requireRole(User actor, Role expectedRole) {
        if (actor == null || actor.getRole() != expectedRole) {
            throw new AccessDeniedException("Access denied: requires role " + expectedRole);
        }
    }

    public void requireTicketOwner(Complaint complaint, User citizen) {
        requireRole(citizen, Role.CITIZEN);
        if (!complaint.getCitizen().getId().equals(citizen.getId())) {
            throw new AccessDeniedException("You do not have permission to access this complaint.");
        }
    }

    public void requireAssignedEngineer(Complaint complaint, User engineer) {
        requireRole(engineer, Role.ENGINEER);
        if (complaint.getEngineer() == null || !complaint.getEngineer().getId().equals(engineer.getId())) {
            throw new AccessDeniedException("This complaint is not assigned to you.");
        }
    }

    public void requireSupervisorCanAccessWard(Complaint complaint, User supervisor) {
        requireRole(supervisor, Role.SUPERVISOR);
        if (supervisor.getWard() != null && !supervisor.getWard().getId().equals(complaint.getWard().getId())) {
            throw new AccessDeniedException("Complaint belongs to a different ward.");
        }
    }

    public void requireStatus(Complaint complaint, ComplaintStatus... allowedStatuses) {
        boolean valid = Arrays.asList(allowedStatuses).contains(complaint.getStatus());
        if (!valid) {
            throw new IllegalStateException("Invalid status transition from " + complaint.getStatus());
        }
    }
}
