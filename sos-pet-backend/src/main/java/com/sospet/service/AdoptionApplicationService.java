package com.sospet.service;

import com.sospet.dto.AdoptionApplicationDTO;
import com.sospet.dto.AnimalDTO;
import com.sospet.dto.UserDTO;
import com.sospet.exception.BusinessException;
import com.sospet.exception.ResourceNotFoundException;
import com.sospet.model.AdoptionApplication;
import com.sospet.model.Animal;
import com.sospet.model.User;
import com.sospet.model.enums.ApplicationStatus;
import com.sospet.repository.AdoptionApplicationRepository;
import com.sospet.repository.AnimalRepository;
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
public class AdoptionApplicationService {
    
    private final AdoptionApplicationRepository applicationRepository;
    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    @Transactional
    public AdoptionApplicationDTO.Response createApplication(AdoptionApplicationDTO.CreateRequest request) {
        User currentUser = getCurrentUser();
        
        // Validar se é um adotante
        if (!currentUser.getRole().name().equals("ADOPTER") && !currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessException("Apenas adotantes podem submeter candidaturas");
        }
        
        // Buscar animal
        Animal animal = animalRepository.findById(request.getAnimalId())
                .orElseThrow(() -> new ResourceNotFoundException("Animal não encontrado"));
        
        // Validar se animal está disponível
        if (!animal.getAdoptionStatus().name().equals("AVAILABLE")) {
            throw new BusinessException("Animal não está disponível para adoção");
        }
        
        // Verificar se já existe candidatura
        List<AdoptionApplication> existing = applicationRepository
                .findByApplicantAndAnimal(currentUser.getId(), animal.getId());
        if (!existing.isEmpty() && existing.stream().anyMatch(AdoptionApplication::isPending)) {
            throw new BusinessException("Você já possui uma candidatura pendente para este animal");
        }
        
        // Validar termos
        if (!request.getAgreesWithTerms() || !request.getAgreesWithHomeVisit() || !request.getAgreesWithFollowUp()) {
            throw new BusinessException("Você deve concordar com todos os termos para submeter a candidatura");
        }
        
        AdoptionApplication application = AdoptionApplication.builder()
                .animal(animal)
                .applicant(currentUser)
                .status(ApplicationStatus.PENDING)
                .occupation(request.getOccupation())
                .age(request.getAge())
                .residenceType(request.getResidenceType())
                .ownsResidence(request.getOwnsResidence())
                .hasYard(request.getHasYard())
                .hasFence(request.getHasFence())
                .hasPetExperience(request.getHasPetExperience())
                .petExperienceDetails(request.getPetExperienceDetails())
                .hasOtherPets(request.getHasOtherPets())
                .otherPetsDetails(request.getOtherPetsDetails())
                .householdSize(request.getHouseholdSize())
                .hasChildren(request.getHasChildren())
                .childrenAges(request.getChildrenAges())
                .hasFinancialConditions(request.getHasFinancialConditions())
                .adoptionReason(request.getAdoptionReason())
                .carePlan(request.getCarePlan())
                .availableTimePerDay(request.getAvailableTimePerDay())
                .travelFrequently(request.getTravelFrequently())
                .travelPlan(request.getTravelPlan())
                .agreesWithHomeVisit(request.getAgreesWithHomeVisit())
                .agreesWithFollowUp(request.getAgreesWithFollowUp())
                .agreesWithTerms(request.getAgreesWithTerms())
                .additionalNotes(request.getAdditionalNotes())
                .build();
        
        application = applicationRepository.save(application);
        return toResponse(application);
    }
    
    @Transactional(readOnly = true)
    public List<AdoptionApplicationDTO.Response> getMyApplications() {
        User currentUser = getCurrentUser();
        return applicationRepository.findByApplicantId(currentUser.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<AdoptionApplicationDTO.Response> getApplicationsForMyAnimals() {
        User currentUser = getCurrentUser();
        return applicationRepository.findByAnimalOwnerId(currentUser.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public AdoptionApplicationDTO.Response getApplicationById(Long id) {
        AdoptionApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        
        User currentUser = getCurrentUser();
        if (!canViewApplication(application, currentUser)) {
            throw new BusinessException("Você não tem permissão para visualizar esta candidatura");
        }
        
        return toResponse(application);
    }
    
    @Transactional
    public AdoptionApplicationDTO.Response evaluateApplication(
            Long id, 
            AdoptionApplicationDTO.EvaluationRequest request) {
        AdoptionApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        
        User currentUser = getCurrentUser();
        if (!application.getAnimal().getOwner().getId().equals(currentUser.getId()) && !isAdmin(currentUser)) {
            throw new BusinessException("Você não tem permissão para avaliar esta candidatura");
        }
        
        application.setStatus(request.getStatus());
        application.setEvaluationNotes(request.getEvaluationNotes());
        application.setEvaluator(currentUser);
        application.setEvaluatedAt(LocalDateTime.now());
        
        application = applicationRepository.save(application);
        return toResponse(application);
    }
    
    private AdoptionApplicationDTO.Response toResponse(AdoptionApplication application) {
        return AdoptionApplicationDTO.Response.builder()
                .id(application.getId())
                .status(application.getStatus())
                .animal(toAnimalResponse(application.getAnimal()))
                .applicant(toUserResponse(application.getApplicant()))
                .occupation(application.getOccupation())
                .age(application.getAge())
                .residenceType(application.getResidenceType())
                .ownsResidence(application.getOwnsResidence())
                .hasYard(application.getHasYard())
                .hasFence(application.getHasFence())
                .adoptionReason(application.getAdoptionReason())
                .carePlan(application.getCarePlan())
                .evaluationNotes(application.getEvaluationNotes())
                .createdAt(application.getCreatedAt().format(formatter))
                .updatedAt(application.getUpdatedAt().format(formatter))
                .build();
    }
    
    private AnimalDTO.Response toAnimalResponse(Animal animal) {
        return AnimalDTO.Response.builder()
                .id(animal.getId())
                .name(animal.getName())
                .type(animal.getType())
                .breed(animal.getBreed())
                .size(animal.getSize())
                .photoUrl(animal.getPhotoUrl())
                .adoptionStatus(animal.getAdoptionStatus())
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
    
    private boolean canViewApplication(AdoptionApplication application, User user) {
        return application.getApplicant().getId().equals(user.getId()) ||
               application.getAnimal().getOwner().getId().equals(user.getId()) ||
               isAdmin(user);
    }
    
    private boolean isAdmin(User user) {
        return user.getRole().name().equals("ADMIN");
    }
}