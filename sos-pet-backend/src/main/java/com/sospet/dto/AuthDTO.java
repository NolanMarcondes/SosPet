package com.sospet.dto;

import com.sospet.model.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.*;

// ===== AuthDTO.java =====
public class AuthDTO {
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        private String email;
        
        @NotBlank(message = "Senha é obrigatória")
        private String password;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisterRequest {
        @NotBlank(message = "Nome completo é obrigatório")
        @Size(min = 3, max = 100)
        private String fullName;
        
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        private String email;
        
        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
        private String password;
        
        @NotBlank(message = "Telefone é obrigatório")
        @Pattern(regexp = "^\\([0-9]{2}\\) [0-9]{4,5}-[0-9]{4}$")
        private String phone;
        
        @NotBlank(message = "CPF/CNPJ é obrigatório")
        private String document;
        
        @NotNull(message = "Tipo de usuário é obrigatório")
        private UserRole role;
        
        private String address;
        private String city;
        private String state;
        private String zipCode;
        private String description;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthResponse {
        private String token;
        private String type = "Bearer";
        private Long userId;
        private String email;
        private String fullName;
        private UserRole role;
    }
}