package com.familytree.config;

import com.familytree.model.User;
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
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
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
     * À appeler dans les contrôleurs avant d'exécuter des opérations sensibles
     */
    public boolean verifyNodeAccess(Long userId, Long targetNodeId) {
        if (authorizationService != null) {
            return authorizationService.hasAccessToNode(userId, targetNodeId);
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur est administrateur
     */
    public boolean isAdmin(User user) {
        if (user != null && user.getRoles() != null) {
            return user.getRoles().stream()
                    .anyMatch(role -> "ADMIN".equals(role.getName()));
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur est coordinateur
     */
    public boolean isCoordinator(User user) {
        if (user != null && user.getRoles() != null) {
            return user.getRoles().stream()
                    .anyMatch(role -> "CORDO".equals(role.getName()));
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur est viewer
     */
    public boolean isViewer(User user) {
        if (user != null && user.getRoles() != null) {
            return user.getRoles().stream()
                    .anyMatch(role -> "VIEWER".equals(role.getName()));
        }
        return false;
    }

    /**
     * Récupère le rootNodeId pour un coordinateur
     */
    public Long getCoordinatorRootNodeId(User user) {
        if (authorizationService != null) {
            return authorizationService.getCoordinatorRootNodeId(user);
        }
        return null;
    }

    /**
     * Récupère le rootNodeId pour un viewer
     */
    public Long getViewerRootNodeId(User user) {
        if (authorizationService != null) {
            return authorizationService.getViewerRootNodeId(user);
        }
        return null;
    }
}