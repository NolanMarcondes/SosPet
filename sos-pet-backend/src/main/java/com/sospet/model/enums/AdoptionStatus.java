package com.sospet.model.enums;

public enum AdoptionStatus {
    AVAILABLE("Disponível"),
    PENDING("Adoção Pendente"),
    ADOPTED("Adotado"),
    UNAVAILABLE("Indisponível");
    
    private String description;
    
    AdoptionStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}