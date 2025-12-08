package com.sospet.controller;

import com.sospet.dto.AnimalDTO;
import com.sospet.model.enums.AdoptionStatus;
import com.sospet.model.enums.AnimalType;
import com.sospet.service.AnimalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/animals")
@RequiredArgsConstructor
public class AnimalController {
    
    private final AnimalService animalService;
    
    @PostMapping
    public ResponseEntity<AnimalDTO.Response> createAnimal(
            @Valid @RequestBody AnimalDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(animalService.createAnimal(request));
    }
    
    @GetMapping
    public ResponseEntity<List<AnimalDTO.Response>> getAllAnimals() {
        return ResponseEntity.ok(animalService.getAllAnimals());
    }
    
    @GetMapping("/available")
    public ResponseEntity<List<AnimalDTO.Response>> getAvailableAnimals() {
        return ResponseEntity.ok(animalService.getAvailableAnimals());
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<List<AnimalDTO.Response>> getAnimalsByType(
            @PathVariable AnimalType type) {
        return ResponseEntity.ok(animalService.getAnimalsByType(type));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AnimalDTO.Response> getAnimalById(@PathVariable Long id) {
        return ResponseEntity.ok(animalService.getAnimalById(id));
    }
    
    @GetMapping("/my-animals")
    public ResponseEntity<List<AnimalDTO.Response>> getMyAnimals() {
        return ResponseEntity.ok(animalService.getMyAnimals());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<AnimalDTO.Response> updateAnimal(
            @PathVariable Long id,
            @Valid @RequestBody AnimalDTO.CreateRequest request) {
        return ResponseEntity.ok(animalService.updateAnimal(id, request));
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<AnimalDTO.Response> updateAdoptionStatus(
            @PathVariable Long id,
            @RequestParam AdoptionStatus status) {
        return ResponseEntity.ok(animalService.updateAdoptionStatus(id, status));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnimal(@PathVariable Long id) {
        animalService.deleteAnimal(id);
        return ResponseEntity.noContent().build();
    }
}