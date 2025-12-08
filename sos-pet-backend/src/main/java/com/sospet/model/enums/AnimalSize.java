package com.sospet.model.enums;

public enum AnimalSize {
    SMALL("Pequeno"),
    MEDIUM("Médio"),
    LARGE("Grande");
    
    private String description;
    
    AnimalSize(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}