package com.sospet.controller;

import com.sospet.dto.AdoptionApplicationDTO;
import com.sospet.service.AdoptionApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/adoption-applications")
@RequiredArgsConstructor
public class AdoptionApplicationController {
    
    private final AdoptionApplicationService applicationService;
    
    @PostMapping
    public ResponseEntity<AdoptionApplicationDTO.Response> createApplication(
            @Valid @RequestBody AdoptionApplicationDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createApplication(request));
    }
    
    @GetMapping("/my-applications")
    public ResponseEntity<List<AdoptionApplicationDTO.Response>> getMyApplications() {
        return ResponseEntity.ok(applicationService.getMyApplications());
    }
    
    @GetMapping("/my-animals-applications")
    public ResponseEntity<List<AdoptionApplicationDTO.Response>> getApplicationsForMyAnimals() {
        return ResponseEntity.ok(applicationService.getApplicationsForMyAnimals());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AdoptionApplicationDTO.Response> getApplicationById(
            @PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }
    
    @PutMapping("/{id}/evaluate")
    public ResponseEntity<AdoptionApplicationDTO.Response> evaluateApplication(
            @PathVariable Long id,
            @Valid @RequestBody AdoptionApplicationDTO.EvaluationRequest request) {
        return ResponseEntity.ok(applicationService.evaluateApplication(id, request));
    }
}