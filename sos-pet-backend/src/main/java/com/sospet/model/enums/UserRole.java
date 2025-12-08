package com.sospet.model.enums;

public enum UserRole {
    ADMIN("ROLE_ADMIN"),
    SHELTER("ROLE_SHELTER"),      // Abrigos/ONGs
    ADOPTER("ROLE_ADOPTER"),      // Adotantes
    PROTECTOR("ROLE_PROTECTOR");  // Protetores Independentes
    
    private String role;
    
    UserRole(String role) {
        this.role = role;
    }
    
    public String getRole() {
        return role;
    }
}