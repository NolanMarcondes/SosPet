package com.sospet.model.enums;

public enum ReportType {
    LOST("Animal Perdido"),
    FOUND("Animal Encontrado"),
    ABUSE("Denúncia de Maus-Tratos"),
    ABANDONMENT("Abandono"),
    EMERGENCY("Emergência");
    
    private String description;
    
    ReportType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
