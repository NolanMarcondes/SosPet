package com.sospet.model.enums;

public enum AnimalGender {
    MALE("Macho"),
    FEMALE("Fêmea"),
    UNKNOWN("Desconhecido");
    
    private String description;
    
    AnimalGender(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
