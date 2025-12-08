package com.sospet.dto;

import com.sospet.model.enums.UserRole;
import lombok.*;

public class UserDTO {
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SimpleResponse {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private UserRole role;
        private String city;
        private String state;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetailedResponse {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String document;
        private UserRole role;
        private String address;
        private String city;
        private String state;
        private String zipCode;
        private String description;
        private Boolean active;
        private String createdAt;
    }
}