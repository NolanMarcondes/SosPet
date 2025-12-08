package com.sospet.service;

import com.sospet.dto.ReportDTO;
import com.sospet.dto.UserDTO;
import com.sospet.exception.BusinessException;
import com.sospet.exception.ResourceNotFoundException;
import com.sospet.model.Report;
import com.sospet.model.User;
import com.sospet.model.enums.ReportStatus;
import com.sospet.model.enums.ReportType;
import com.sospet.repository.ReportRepository;
import com.sospet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    @Transactional
    public ReportDTO.Response createReport(ReportDTO.CreateRequest request) {
        User reporter = null;
        
        if (!request.getAnonymous()) {
            try {
                reporter = getCurrentUser();
            } catch (Exception e) {
                throw new BusinessException("Denúncias não anônimas requerem autenticação");
            }
        }
        
        Report report = Report.builder()
                .type(request.getType())
                .status(ReportStatus.OPEN)
                .title(request.getTitle())
                .description(request.getDescription())
                .animalType(request.getAnimalType())
                .breed(request.getBreed())
                .color(request.getColor())
                .size(request.getSize())
                .gender(request.getGender())
                .distinctiveFeatures(request.getDistinctiveFeatures())
                .location(request.getLocation())
                .city(request.getCity())
                .state(request.getState())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .incidentDate(request.getIncidentDate())
                .contactName(request.getContactName())
                .contactPhone(request.getContactPhone())
                .contactEmail(request.getContactEmail())
                .urgent(request.getUrgent())
                .urgencyReason(request.getUrgencyReason())
                .photoUrls(request.getPhotoUrls())
                .anonymous(request.getAnonymous())
                .reporter(reporter)
                .build();
        
        report = reportRepository.save(report);
        return toResponse(report);
    }
    
    @Transactional(readOnly = true)
    public List<ReportDTO.Response> getAllReports() {
        return reportRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ReportDTO.Response> getOpenReports() {
        return reportRepository.findOpenReports().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ReportDTO.Response> getReportsByType(ReportType type) {
        return reportRepository.findOpenByType(type).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ReportDTO.Response getReportById(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Denúncia não encontrada"));
        return toResponse(report);
    }
    
    @Transactional
    public ReportDTO.Response updateReportStatus(Long id, ReportStatus status) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Denúncia não encontrada"));
        
        User currentUser = getCurrentUser();
        if (!canManageReports(currentUser)) {
            throw new BusinessException("Você não tem permissão para atualizar denúncias");
        }
        
        report.setStatus(status);
        if (status == ReportStatus.RESOLVED || status == ReportStatus.CLOSED) {
            report.setResolvedAt(LocalDateTime.now());
            report.setResolvedBy(currentUser);
        }
        
        report = reportRepository.save(report);
        return toResponse(report);
    }
    
    private ReportDTO.Response toResponse(Report report) {
        return ReportDTO.Response.builder()
                .id(report.getId())
                .type(report.getType())
                .status(report.getStatus())
                .title(report.getTitle())
                .description(report.getDescription())
                .animalType(report.getAnimalType())
                .breed(report.getBreed())
                .color(report.getColor())
                .location(report.getLocation())
                .city(report.getCity())
                .urgent(report.getUrgent())
                .photoUrls(report.getPhotoUrls())
                .anonymous(report.getAnonymous())
                .reporter(report.getReporter() != null ? toUserResponse(report.getReporter()) : null)
                .createdAt(report.getCreatedAt().format(formatter))
                .build();
    }
    
    private UserDTO.SimpleResponse toUserResponse(User user) {
        return UserDTO.SimpleResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .city(user.getCity())
                .state(user.getState())
                .build();
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }
    
    private boolean canManageReports(User user) {
        return user.getRole().name().equals("SHELTER") || 
               user.getRole().name().equals("PROTECTOR") || 
               user.getRole().name().equals("ADMIN");
    }
}