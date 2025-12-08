package com.sospet.config;

import com.sospet.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                
                // Animals - Leitura pública, escrita autenticada
                .requestMatchers(HttpMethod.GET, "/animals/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/animals/**").hasAnyRole("SHELTER", "PROTECTOR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/animals/**").hasAnyRole("SHELTER", "PROTECTOR", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/animals/**").hasAnyRole("SHELTER", "PROTECTOR", "ADMIN")
                
                // Adoption Applications - Requer autenticação
                .requestMatchers(HttpMethod.POST, "/adoption-applications/**").hasAnyRole("ADOPTER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/adoption-applications/my-applications").hasAnyRole("ADOPTER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/adoption-applications/**").hasAnyRole("SHELTER", "PROTECTOR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/adoption-applications/**").hasAnyRole("SHELTER", "PROTECTOR", "ADMIN")
                
                // Reports - Leitura pública, criação autenticada
                .requestMatchers(HttpMethod.GET, "/reports/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/reports/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/reports/**").hasAnyRole("SHELTER", "PROTECTOR", "ADMIN")
                
                // Users - Apenas autenticados
                .requestMatchers("/users/**").authenticated()
                
                // Demais endpoints requerem autenticação
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions().disable()); // Para H2 Console
        
        return http.build();
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
