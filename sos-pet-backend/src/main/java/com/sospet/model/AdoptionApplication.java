package com.sospet.model;

import com.sospet.model.enums.ApplicationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "adoption_applications")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdoptionApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Status é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;
    
    // === Informações Pessoais ===
    @NotBlank(message = "Ocupação é obrigatória")
    @Size(min = 3, max = 100, message = "Ocupação deve ter entre 3 e 100 caracteres")
    @Column(nullable = false, length = 100)
    private String occupation;
    
    @NotNull(message = "Idade é obrigatória")
    @Min(value = 18, message = "Adotante deve ter no mínimo 18 anos")
    @Max(value = 120, message = "Idade inválida")
    @Column(nullable = false)
    private Integer age;
    
    // === Informações Residenciais ===
    @NotBlank(message = "Tipo de residência é obrigatório")
    @Pattern(regexp = "CASA|APARTAMENTO|CHACARA|OUTRO", 
             message = "Tipo de residência inválido")
    @Column(nullable = false, length = 20)
    private String residenceType; // CASA, APARTAMENTO, CHACARA, OUTRO
    
    @NotNull(message = "Propriedade da residência é obrigatória")
    @Column(nullable = false)
    private Boolean ownsResidence;
    
    @NotNull(message = "Informação sobre quintal é obrigatória")
    @Column(nullable = false)
    private Boolean hasYard;
    
    @NotNull(message = "Informação sobre cerca é obrigatória")
    @Column(nullable = false)
    private Boolean hasFence;
    
    // === Experiência com Animais ===
    @NotNull(message = "Informação sobre experiência prévia é obrigatória")
    @Column(nullable = false)
    private Boolean hasPetExperience;
    
    @Size(max = 500, message = "Experiência deve ter no máximo 500 caracteres")
    @Column(length = 500)
    private String petExperienceDetails;
    
    @NotNull(message = "Informação sobre outros pets é obrigatória")
    @Column(nullable = false)
    private Boolean hasOtherPets;
    
    @Size(max = 500, message = "Detalhes dos pets devem ter no máximo 500 caracteres")
    @Column(length = 500)
    private String otherPetsDetails;
    
    // === Condições e Comprometimento ===
    @NotNull(message = "Número de pessoas na residência é obrigatório")
    @Min(value = 1, message = "Deve haver ao menos 1 pessoa na residência")
    @Max(value = 50, message = "Número de pessoas muito alto")
    @Column(nullable = false)
    private Integer householdSize;
    
    @NotNull(message = "Informação sobre crianças é obrigatória")
    @Column(nullable = false)
    private Boolean hasChildren;
    
    @Size(max = 200, message = "Idades das crianças devem ter no máximo 200 caracteres")
    @Column(length = 200)
    private String childrenAges;
    
    @NotNull(message = "Disponibilidade financeira é obrigatória")
    @Column(nullable = false)
    private Boolean hasFinancialConditions;
    
    @NotBlank(message = "Motivo da adoção é obrigatório")
    @Size(min = 50, max = 1000, message = "Motivo deve ter entre 50 e 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String adoptionReason;
    
    @NotBlank(message = "Plano de cuidados é obrigatório")
    @Size(min = 50, max = 1000, message = "Plano de cuidados deve ter entre 50 e 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String carePlan;
    
    @NotNull(message = "Comprometimento com tempo é obrigatório")
    @Min(value = 1, message = "Tempo disponível deve ser no mínimo 1 hora")
    @Max(value = 24, message = "Tempo disponível não pode exceder 24 horas")
    @Column(nullable = false)
    private Integer availableTimePerDay; // Em horas
    
    @NotNull(message = "Informação sobre viagens é obrigatória")
    @Column(nullable = false)
    private Boolean travelFrequently;
    
    @Size(max = 500, message = "Plano durante viagens deve ter no máximo 500 caracteres")
    @Column(length = 500)
    private String travelPlan; // O que fará com o pet durante viagens
    
    // === Concordâncias ===
    @NotNull(message = "Termo de visita é obrigatório")
    @Column(nullable = false)
    private Boolean agreesWithHomeVisit = false;
    
    @NotNull(message = "Termo de acompanhamento é obrigatório")
    @Column(nullable = false)
    private Boolean agreesWithFollowUp = false;
    
    @NotNull(message = "Termo de responsabilidade é obrigatório")
    @Column(nullable = false)
    private Boolean agreesWithTerms = false;
    
    // === Informações Adicionais ===
    @Size(max = 1000, message = "Observações devem ter no máximo 1000 caracteres")
    @Column(length = 1000)
    private String additionalNotes;
    
    @Size(max = 1000, message = "Avaliação deve ter no máximo 1000 caracteres")
    @Column(length = 1000)
    private String evaluationNotes; // Notas do avaliador
    
    @Column
    private LocalDateTime evaluatedAt;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // Relacionamentos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluator_id")
    private User evaluator; // Quem avaliou a candidatura
    
    // Métodos auxiliares
    public boolean isApproved() {
        return status == ApplicationStatus.APPROVED;
    }
    
    public boolean isPending() {
        return status == ApplicationStatus.PENDING || status == ApplicationStatus.UNDER_REVIEW;
    }
}