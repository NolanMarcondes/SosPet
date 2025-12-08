package com.sospet.model.enums;

public enum ReportStatus {
    OPEN("Aberto"),
    IN_PROGRESS("Em Andamento"),
    RESOLVED("Resolvido"),
    CLOSED("Fechado");
    
    private String description;
    
    ReportStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}