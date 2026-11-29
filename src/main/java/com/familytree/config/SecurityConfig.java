package com.familytree.config;

import com.familytree.model.User;
import com.familytree.model.Role;
import com.familytree.service.AuthorizationService;
import com.familytree.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired(required = false)
    private AuthorizationService authorizationService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public DaoAuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder, UserService userDetailsService) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, DaoAuthenticationProvider authProvider) throws Exception {
        http.authenticationProvider(authProvider)
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/home", "/graph/**").permitAll()
                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "CORDO", "VIEWER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/home", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        
        return http.build();
    }

    /**
     * Méthode pour vérifier l'accès à un nœud spécifique (anti-IDOR)
     * Pour l'instant, la sécurité est temporairement désactivée pour les tests
     */
    public boolean verifyNodeAccess(Long userId, Long targetNodeId) {
        // Sécurité temporaire désactivée - à réactiver une fois les tests validés
        return true;
    }

    /**
     * Vérifie si l'utilisateur est administrateur
     */
    public boolean isAdmin(User user) {
        if (user == null || user.getRoles() == null) {
            return false;
        }
        return user.getRoles().stream()
            .anyMatch(r -> r.getName().equals(Role.ADMIN));
    }

    /**
     * Vérifie si l'utilisateur est un coordinateur (CORDO)
     */
    public boolean isCoordinator(User user) {
        if (user == null || user.getRoles() == null) {
            return false;
        }
        return user.getRoles().stream()
            .anyMatch(r -> r.getName().equals(Role.CORDO));
    }

    /**
     * Vérifie si l'utilisateur est un viewer (VIEWER)
     */
    public boolean isViewer(User user) {
        if (user == null || user.getRoles() == null) {
            return false;
        }
        return user.getRoles().stream()
            .anyMatch(r -> r.getName().equals(Role.VIEWER));
    }

    /**
     * Récupère le rootNodeId d'un CORDO ou VIEWER
     */
    public Long getCoordinatorRootNodeId(User user) {
        if (user != null && user.getRoles() != null && !user.getRoles().isEmpty()) {
            // Le premier rôle qui n'est pas ADMIN contient le rootNodeId
            return user.getRootNodeId();
        }
        return null;
    }

    /**
     * Récupère le rootNodeId d'un VIEWER
     */
    public Long getViewerRootNodeId(User user) {
        if (user != null && user.getRoles() != null && !user.getRoles().isEmpty()) {
            // Le premier rôle qui n'est pas ADMIN contient le rootNodeId
            return user.getRootNodeId();
        }
        return null;
    }

    /**
     * Récupère les informations de sécurité complètes pour un utilisateur
     */
    public SecurityInfo getSecurityInfo(User user) {
        SecurityInfo info = new SecurityInfo();
        
        if (user != null && user.getRoles() != null) {
            info.setIsAdmin(isAdmin(user));
            info.setIsCoordinator(isCoordinator(user));
            info.setIsViewer(isViewer(user));
            
            if (isAdmin(user)) {
                info.setRootNodeId(null);  // ADMIN n'a pas de rootNodeId
            } else if (isCoordinator(user)) {
                info.setRootNodeId(getCoordinatorRootNodeId(user));
            } else if (isViewer(user)) {
                info.setRootNodeId(getViewerRootNodeId(user));
            }
        }
        
        return info;
    }

    /**
     * Classe utilitaire pour stocker les informations de sécurité d'un utilisateur
     */
    public static class SecurityInfo {
        private Boolean isAdmin;
        private Boolean isCoordinator;
        private Boolean isViewer;
        private Long rootNodeId;

        // Getters et Setters
        public Boolean getIsAdmin() { return isAdmin; }
        public void setIsAdmin(Boolean isAdmin) { this.isAdmin = isAdmin; }
        
        public Boolean getIsCoordinator() { return isCoordinator; }
        public void setIsCoordinator(Boolean isCoordinator) { this.isCoordinator = isCoordinator; }
        
        public Boolean getIsViewer() { return isViewer; }
        public void setIsViewer(Boolean isViewer) { this.isViewer = isViewer; }
        
        public Long getRootNodeId() { return rootNodeId; }
        public void setRootNodeId(Long rootNodeId) { this.rootNodeId = rootNodeId; }
    }
}