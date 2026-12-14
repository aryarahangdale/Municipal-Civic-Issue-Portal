package com.municipal.redressal.repository;

import com.municipal.redressal.entity.Complaint;
import com.municipal.redressal.entity.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {

    // --- Base & Shared Queries ---
    Optional<Complaint> findByTicketNo(String ticketNo);

    Page<Complaint> findByCitizenEmailOrderByIdDesc(String email, Pageable pageable);

    @Query("SELECT c FROM Complaint c WHERE c.citizen.email = :email AND " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(c.ticketNo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.landmark) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY c.id DESC")
    Page<Complaint> searchCitizenTickets(@Param("email") String email,
                                         @Param("status") ComplaintStatus status,
                                         @Param("keyword") String keyword,
                                         Pageable pageable);

    @Query("SELECT COUNT(c) > 0 FROM Complaint c WHERE " +
           "c.citizen.id = :citizenId AND " +
           "c.ward.id = :wardId AND " +
           "c.category.id = :categoryId AND " +
           "LOWER(TRIM(c.landmark)) = LOWER(TRIM(:landmark)) AND " +
           "c.status IN ('SUBMITTED', 'ASSIGNED', 'IN_PROGRESS')")
    boolean existsOpenCitizenDuplicate(@Param("citizenId") Long citizenId,
                                       @Param("wardId") Long wardId,
                                       @Param("categoryId") Long categoryId,
                                       @Param("landmark") String landmark);

    List<Complaint> findByEngineerIdOrderByIdDesc(Long engineerId);

    @Query("SELECT c FROM Complaint c WHERE c.slaDeadline < :now AND c.status NOT IN ('RESOLVED', 'CLOSED')")
    List<Complaint> findOverdueUnresolved(@Param("now") LocalDateTime now);

    // --- Supervisor Analytics & Queue Filtering ---
    long countByStatusNotIn(List<ComplaintStatus> statuses);

    long countByStatus(ComplaintStatus status);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.slaDeadline < :now AND c.status NOT IN ('RESOLVED', 'CLOSED')")
    long countOverdueUnresolved(@Param("now") LocalDateTime now);

    @Query("SELECT c.category.categoryName, COUNT(c) FROM Complaint c GROUP BY c.category.categoryName")
    List<Object[]> countComplaintsByCategory();

    @Query("SELECT c FROM Complaint c WHERE " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:categoryId IS NULL OR c.category.id = :categoryId) AND " +
           "(:wardId IS NULL OR c.ward.id = :wardId) AND " +
           "(:overdueOnly = false OR (c.slaDeadline < :now AND c.status NOT IN ('RESOLVED', 'CLOSED'))) " +
           "ORDER BY c.escalated DESC, c.createdAt DESC")
    List<Complaint> findFilteredQueue(@Param("status") ComplaintStatus status,
                                      @Param("wardId") Long wardId,
                                      @Param("categoryId") Long categoryId,
                                      @Param("overdueOnly") boolean overdueOnly,
                                      @Param("now") LocalDateTime now);
}