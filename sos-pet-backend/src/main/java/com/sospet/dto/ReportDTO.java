package com.sospet.dto;

import com.sospet.model.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class ReportDTO {
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotNull(message = "Tipo é obrigatório")
        private ReportType type;
        
        @NotBlank(message = "Título é obrigatório")
        @Size(min = 5, max = 100)
        private String title;
        
        @NotBlank(message = "Descrição é obrigatória")
        @Size(min = 20, max = 2000)
        private String description;
        
        private AnimalType animalType;
        private String breed;
        private String color;
        private AnimalSize size;
        private AnimalGender gender;
        private String distinctiveFeatures;
        
        @NotBlank(message = "Localização é obrigatória")
        @Size(min = 10, max = 500)
        private String location;
        
        private String city;
        private String state;
        private Double latitude;
        private Double longitude;
        
        @NotNull(message = "Data do ocorrido é obrigatória")
        @PastOrPresent
        private LocalDateTime incidentDate;
        
        @NotBlank(message = "Nome de contato é obrigatório")
        @Size(min = 3, max = 100)
        private String contactName;
        
        @NotBlank(message = "Telefone de contato é obrigatório")
        @Pattern(regexp = "^\\([0-9]{2}\\) [0-9]{4,5}-[0-9]{4}$")
        private String contactPhone;
        
        @Email
        private String contactEmail;
        
        @NotNull
        private Boolean urgent;
        
        private String urgencyReason;
        private List<String> photoUrls;
        private Boolean anonymous = false;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private ReportType type;
        private ReportStatus status;
        private String title;
        private String description;
        private AnimalType animalType;
        private String breed;
        private String color;
        private String location;
        private String city;
        private Boolean urgent;
        private List<String> photoUrls;
        private Boolean anonymous;
        private UserDTO.SimpleResponse reporter;
        private String createdAt;
    }
}
