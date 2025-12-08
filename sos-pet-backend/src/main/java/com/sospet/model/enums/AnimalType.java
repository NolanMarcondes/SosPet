package com.sospet.model.enums;

public enum AnimalType {
    DOG("Cachorro"),
    CAT("Gato"),
    BIRD("Pássaro"),
    RABBIT("Coelho"),
    OTHER("Outro");
    
    private String description;
    
    AnimalType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}