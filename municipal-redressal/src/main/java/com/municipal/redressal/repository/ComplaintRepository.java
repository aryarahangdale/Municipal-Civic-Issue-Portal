package com.municipal.redressal.repository;

import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {

    Optional<Complaint> findByTicketNo(String ticketNo);

    Page<Complaint> findByCitizenEmailOrderByIdDesc(String email, Pageable pageable);

    List<Complaint> findByEngineerIdOrderByIdDesc(Long engineerId);

    List<Complaint> findByWardIdOrderByIdDesc(Long wardId);

    List<Complaint> findByWardIdAndStatusOrderByIdDesc(Long wardId, ComplaintStatus status);

    @Query("SELECT c FROM Complaint c WHERE c.slaDeadline < :now AND c.status NOT IN ('RESOLVED', 'CLOSED')")
    List<Complaint> findOverdueUnresolved(@Param("now") LocalDateTime now);
}