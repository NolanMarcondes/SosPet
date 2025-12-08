package com.sospet.repository;

import com.sospet.model.Report;
import com.sospet.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByType(ReportType type);
    List<Report> findByStatus(ReportStatus status);
    List<Report> findByReporterId(Long reporterId);
    List<Report> findByUrgentTrue();
    
    @Query("SELECT r FROM Report r WHERE r.status IN ('OPEN', 'IN_PROGRESS') ORDER BY r.urgent DESC, r.createdAt DESC")
    List<Report> findOpenReports();
    
    @Query("SELECT r FROM Report r WHERE r.city = :city AND r.status = 'OPEN'")
    List<Report> findOpenReportsByCity(@Param("city") String city);
    
    @Query("SELECT r FROM Report r WHERE r.incidentDate >= :startDate AND r.incidentDate <= :endDate")
    List<Report> findByIncidentDateBetween(@Param("startDate") LocalDateTime startDate, 
                                            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT r FROM Report r WHERE r.type = :type AND r.status = 'OPEN' ORDER BY r.urgent DESC, r.createdAt DESC")
    List<Report> findOpenByType(@Param("type") ReportType type);
}	