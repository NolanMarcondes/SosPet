package com.sospet.model.enums;

public enum ApplicationStatus {
    PENDING("Pendente"),
    UNDER_REVIEW("Em Análise"),
    APPROVED("Aprovado"),
    REJECTED("Rejeitado"),
    CANCELLED("Cancelado");
    
    private String description;
    
    ApplicationStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}