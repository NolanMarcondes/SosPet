package com.sospet.controller;

import com.sospet.dto.ReportDTO;
import com.sospet.model.enums.ReportStatus;
import com.sospet.model.enums.ReportType;
import com.sospet.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    
    @PostMapping
    public ResponseEntity<ReportDTO.Response> createReport(
            @Valid @RequestBody ReportDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.createReport(request));
    }
    
    @GetMapping
    public ResponseEntity<List<ReportDTO.Response>> getAllReports() {
        return ResponseEntity.ok(reportService.getAllReports());
    }
    
    @GetMapping("/open")
    public ResponseEntity<List<ReportDTO.Response>> getOpenReports() {
        return ResponseEntity.ok(reportService.getOpenReports());
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<List<ReportDTO.Response>> getReportsByType(
            @PathVariable ReportType type) {
        return ResponseEntity.ok(reportService.getReportsByType(type));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ReportDTO.Response> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<ReportDTO.Response> updateReportStatus(
            @PathVariable Long id,
            @RequestParam ReportStatus status) {
        return ResponseEntity.ok(reportService.updateReportStatus(id, status));
    }
}