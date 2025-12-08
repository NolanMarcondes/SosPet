package com.sospet.dto;

import com.sospet.model.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

public class AnimalDTO {
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotBlank(message = "Nome é obrigatório")
        @Size(min = 2, max = 50)
        private String name;
        
        @NotNull(message = "Tipo é obrigatório")
        private AnimalType type;
        
        private String breed;
        
        @NotNull(message = "Gênero é obrigatório")
        private AnimalGender gender;
        
        @NotNull(message = "Porte é obrigatório")
        private AnimalSize size;
        
        @NotBlank(message = "Cor é obrigatória")
        private String color;
        
        @Past(message = "Data de nascimento deve estar no passado")
        private LocalDate birthDate;
        
        @Min(0)
        @Max(50)
        private Integer approximateAge;
        
        @DecimalMin("0.0")
        @DecimalMax("500.0")
        private Double weight;
        
        @NotBlank(message = "Descrição é obrigatória")
        @Size(min = 20, max = 2000)
        private String description;
        
        private String history;
        private Boolean vaccinated = false;
        private String vaccineInfo;
        private Boolean neutered = false;
        private Boolean dewormed = false;
        private Boolean specialNeeds = false;
        private String specialNeedsDescription;
        private Boolean goodWithKids = true;
        private Boolean goodWithDogs = true;
        private Boolean goodWithCats = true;
        private String photoUrl;
        private List<String> additionalPhotos;
        private String location;
        private Double latitude;
        private Double longitude;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private AnimalType type;
        private String breed;
        private AnimalGender gender;
        private AnimalSize size;
        private String color;
        private Integer age;
        private Double weight;
        private AdoptionStatus adoptionStatus;
        private String description;
        private String history;
        private Boolean vaccinated;
        private String vaccineInfo;
        private Boolean neutered;
        private Boolean dewormed;
        private Boolean specialNeeds;
        private String specialNeedsDescription;
        private Boolean goodWithKids;
        private Boolean goodWithDogs;
        private Boolean goodWithCats;
        private String photoUrl;
        private List<String> additionalPhotos;
        private String location;
        private UserDTO.SimpleResponse owner;
        private Long applicationCount;
    }
}
