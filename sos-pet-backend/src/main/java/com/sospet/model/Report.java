package com.sospet.model;

import com.sospet.model.enums.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "reports")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Tipo de denúncia é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportType type;
    
    @NotNull(message = "Status é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status;
    
    @NotBlank(message = "Título é obrigatório")
    @Size(min = 5, max = 100, message = "Título deve ter entre 5 e 100 caracteres")
    @Column(nullable = false, length = 100)
    private String title;
    
    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 20, max = 2000, message = "Descrição deve ter entre 20 e 2000 caracteres")
    @Column(nullable = false, length = 2000)
    private String description;
    
    // === Informações do Animal ===
    @Enumerated(EnumType.STRING)
    @Column
    private AnimalType animalType;
    
    @Size(max = 50, message = "Raça deve ter no máximo 50 caracteres")
    @Column(length = 50)
    private String breed;
    
    @Size(max = 50, message = "Cor deve ter no máximo 50 caracteres")
    @Column(length = 50)
    private String color;
    
    @Enumerated(EnumType.STRING)
    @Column
    private AnimalSize size;
    
    @Enumerated(EnumType.STRING)
    @Column
    private AnimalGender gender;
    
    @Size(max = 500, message = "Características distintivas devem ter no máximo 500 caracteres")
    @Column(length = 500)
    private String distinctiveFeatures;
    
    // === Localização ===
    @NotBlank(message = "Endereço é obrigatório")
    @Size(min = 10, max = 500, message = "Endereço deve ter entre 10 e 500 caracteres")
    @Column(nullable = false, length = 500)
    private String location;
    
    @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres")
    @Column(length = 100)
    private String city;
    
    @Pattern(regexp = "^[A-Z]{2}$", message = "Estado inválido (ex: SP, RJ)")
    @Column(length = 2)
    private String state;
    
    @Column
    private Double latitude;
    
    @Column
    private Double longitude;
    
    // === Data e Hora do Ocorrido ===
    @NotNull(message = "Data do ocorrido é obrigatória")
    @PastOrPresent(message = "Data do ocorrido não pode ser futura")
    @Column(nullable = false)
    private LocalDateTime incidentDate;
    
    // === Contato ===
    @NotBlank(message = "Nome do contato é obrigatório")
    @Size(min = 3, max = 100, message = "Nome do contato deve ter entre 3 e 100 caracteres")
    @Column(nullable = false, length = 100)
    private String contactName;
    
    @NotBlank(message = "Telefone de contato é obrigatório")
    @Pattern(regexp = "^\\([0-9]{2}\\) [0-9]{4,5}-[0-9]{4}$", 
             message = "Telefone inválido. Use o formato: (11) 98765-4321")
    @Column(nullable = false, length = 20)
    private String contactPhone;
    
    @Email(message = "Email de contato inválido")
    @Column(length = 100)
    private String contactEmail;
    
    // === Urgência ===
    @NotNull(message = "Nível de urgência é obrigatório")
    @Column(nullable = false)
    private Boolean urgent = false;
    
    @Size(max = 500, message = "Motivo da urgência deve ter no máximo 500 caracteres")
    @Column(length = 500)
    private String urgencyReason;
    
    // === Mídia ===
    @ElementCollection
    @CollectionTable(name = "report_photos", joinColumns = @JoinColumn(name = "report_id"))
    @Column(name = "photo_url", length = 500)
    private List<String> photoUrls;
    
    // === Acompanhamento ===
    @Size(max = 2000, message = "Notas de acompanhamento devem ter no máximo 2000 caracteres")
    @Column(length = 2000)
    private String followUpNotes;
    
    @Column
    private LocalDateTime resolvedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_id")
    private User resolvedBy;
    
    @Size(max = 1000, message = "Resolução deve ter no máximo 1000 caracteres")
    @Column(length = 1000)
    private String resolution;
    
    // === Denúncia Anônima ===
    @Column(nullable = false)
    private Boolean anonymous = false;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // Relacionamentos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    private User reporter;
    
    // Métodos auxiliares
    public boolean isOpen() {
        return status == ReportStatus.OPEN || status == ReportStatus.IN_PROGRESS;
    }
    
    public boolean isEmergency() {
        return type == ReportType.EMERGENCY || urgent;
    }
}