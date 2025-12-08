package com.sospet.service;

import com.sospet.dto.AuthDTO;
import com.sospet.exception.BusinessException;
import com.sospet.model.User;
import com.sospet.repository.UserRepository;
import com.sospet.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    @Transactional
    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        // Validações
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email já cadastrado");
        }
        
        if (userRepository.existsByDocument(request.getDocument())) {
            throw new BusinessException("CPF/CNPJ já cadastrado");
        }
        
        // Criar usuário
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .document(request.getDocument())
                .role(request.getRole())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .description(request.getDescription())
                .active(true)
                .emailVerified(true) // Em produção, implementar verificação por email
                .build();
        
        user = userRepository.save(user);
        
        // Gerar token
        String jwtToken = jwtService.generateToken(user);
        
        return AuthDTO.AuthResponse.builder()
                .token(jwtToken)
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }
    
    @Transactional(readOnly = true)
    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        // Autenticar
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        // Buscar usuário
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
        
        if (!user.getActive()) {
            throw new BusinessException("Usuário inativo");
        }
        
        // Gerar token
        String jwtToken = jwtService.generateToken(user);
        
        return AuthDTO.AuthResponse.builder()
                .token(jwtToken)
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }
}