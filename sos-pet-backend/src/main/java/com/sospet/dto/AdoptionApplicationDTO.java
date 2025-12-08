package com.sospet.dto;

import com.sospet.model.enums.ApplicationStatus;
import jakarta.validation.constraints.*;
import lombok.*;

public class AdoptionApplicationDTO {
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotNull(message = "ID do animal é obrigatório")
        private Long animalId;
        
        @NotBlank(message = "Ocupação é obrigatória")
        @Size(min = 3, max = 100)
        private String occupation;
        
        @NotNull @Min(18) @Max(120)
        private Integer age;
        
        @NotBlank
        @Pattern(regexp = "CASA|APARTAMENTO|CHACARA|OUTRO")
        private String residenceType;
        
        @NotNull
        private Boolean ownsResidence;
        
        @NotNull
        private Boolean hasYard;
        
        @NotNull
        private Boolean hasFence;
        
        @NotNull
        private Boolean hasPetExperience;
        
        private String petExperienceDetails;
        
        @NotNull
        private Boolean hasOtherPets;
        
        private String otherPetsDetails;
        
        @NotNull @Min(1) @Max(50)
        private Integer householdSize;
        
        @NotNull
        private Boolean hasChildren;
        
        private String childrenAges;
        
        @NotNull
        private Boolean hasFinancialConditions;
        
        @NotBlank
        @Size(min = 50, max = 1000)
        private String adoptionReason;
        
        @NotBlank
        @Size(min = 50, max = 1000)
        private String carePlan;
        
        @NotNull @Min(1) @Max(24)
        private Integer availableTimePerDay;
        
        @NotNull
        private Boolean travelFrequently;
        
        private String travelPlan;
        
        @NotNull
        private Boolean agreesWithHomeVisit;
        
        @NotNull
        private Boolean agreesWithFollowUp;
        
        @NotNull
        private Boolean agreesWithTerms;
        
        private String additionalNotes;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private ApplicationStatus status;
        private AnimalDTO.Response animal;
        private UserDTO.SimpleResponse applicant;
        private String occupation;
        private Integer age;
        private String residenceType;
        private Boolean ownsResidence;
        private Boolean hasYard;
        private Boolean hasFence;
        private String adoptionReason;
        private String carePlan;
        private String evaluationNotes;
        private String createdAt;
        private String updatedAt;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EvaluationRequest {
        @NotNull
        private ApplicationStatus status;
        
        @Size(max = 1000)
        private String evaluationNotes;
    }
}
