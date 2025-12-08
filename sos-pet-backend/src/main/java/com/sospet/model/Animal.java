package com.sospet.model;

import com.sospet.model.enums.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "animals")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Animal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Nome do animal é obrigatório")
    @Size(min = 2, max = 50, message = "Nome deve ter entre 2 e 50 caracteres")
    @Column(nullable = false, length = 50)
    private String name;
    
    @NotNull(message = "Tipo de animal é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalType type;
    
    @Size(max = 50, message = "Raça deve ter no máximo 50 caracteres")
    @Column(length = 50)
    private String breed; // Raça
    
    @NotNull(message = "Gênero é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalGender gender;
    
    @NotNull(message = "Porte é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalSize size;
    
    @NotNull(message = "Cor é obrigatória")
    @Size(min = 3, max = 50, message = "Cor deve ter entre 3 e 50 caracteres")
    @Column(nullable = false, length = 50)
    private String color;
    
    @Past(message = "Data de nascimento deve estar no passado")
    @Column
    private LocalDate birthDate;
    
    @Min(value = 0, message = "Idade aproximada não pode ser negativa")
    @Max(value = 50, message = "Idade aproximada muito alta")
    @Column
    private Integer approximateAge; // Em anos
    
    @DecimalMin(value = "0.0", message = "Peso não pode ser negativo")
    @DecimalMax(value = "500.0", message = "Peso muito alto")
    @Column
    private Double weight; // Em kg
    
    @NotNull(message = "Status de adoção é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdoptionStatus adoptionStatus;
    
    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 20, max = 2000, message = "Descrição deve ter entre 20 e 2000 caracteres")
    @Column(nullable = false, length = 2000)
    private String description;
    
    @Size(max = 1000, message = "História deve ter no máximo 1000 caracteres")
    @Column(length = 1000)
    private String history; // História do resgate
    
    @Column(nullable = false)
    private Boolean vaccinated = false;
    
    @Size(max = 500, message = "Informações de vacinas devem ter no máximo 500 caracteres")
    @Column(length = 500)
    private String vaccineInfo;
    
    @Column(nullable = false)
    private Boolean neutered = false; // Castrado
    
    @Column(nullable = false)
    private Boolean dewormed = false; // Vermifugado
    
    @Column(nullable = false)
    private Boolean specialNeeds = false;
    
    @Size(max = 500, message = "Necessidades especiais devem ter no máximo 500 caracteres")
    @Column(length = 500)
    private String specialNeedsDescription;
    
    @Column(nullable = false)
    private Boolean goodWithKids = true;
    
    @Column(nullable = false)
    private Boolean goodWithDogs = true;
    
    @Column(nullable = false)
    private Boolean goodWithCats = true;
    
    @Size(max = 500, message = "URL da foto deve ter no máximo 500 caracteres")
    @Column(length = 500)
    private String photoUrl;
    
    @ElementCollection
    @CollectionTable(name = "animal_photos", joinColumns = @JoinColumn(name = "animal_id"))
    @Column(name = "photo_url", length = 500)
    private List<String> additionalPhotos;
    
    @Size(max = 200, message = "Localização deve ter no máximo 200 caracteres")
    @Column(length = 200)
    private String location;
    
    @Column
    private Double latitude;
    
    @Column
    private Double longitude;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // Relacionamentos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner; // Abrigo ou protetor responsável
    
    @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AdoptionApplication> applications;
    
    // Métodos auxiliares
    public Integer calculateAge() {
        if (birthDate != null) {
            return LocalDate.now().getYear() - birthDate.getYear();
        }
        return approximateAge;
    }
}