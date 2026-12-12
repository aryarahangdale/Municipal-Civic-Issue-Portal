package com.municipal.redressal.repository;

import com.municipal.redressal.entity.CitizenFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CitizenFeedbackRepository extends JpaRepository<CitizenFeedback, Long> {
    Optional<CitizenFeedback> findByComplaintId(Long complaintId);
}