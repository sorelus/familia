package com.familytree.config;

import com.familytree.model.Role;
import com.familytree.model.User;
import com.familytree.repository.RoleRepository;
import com.familytree.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner initializeData() {
        return args -> {
            // Check if admin user exists, create it if not
            if (!userService.existsByUsername("admin")) {
                // Create ADMIN role if it doesn't exist
                Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role("ADMIN")));
                
                // Create the default admin user with password from env or default
                String adminPassword = System.getenv("ADMIN_PASSWORD");
                if (adminPassword == null || adminPassword.isEmpty()) {
                    adminPassword = "admin123";
                }
                
                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                
                User adminUser = new User();
                adminUser.setUsername("admin");
                // Ne pas encoder ici - l'encodage sera fait par saveUser() qui détecte le hash BCrypt existant
                adminUser.setPassword(adminPassword);
                adminUser.setRoles(roles);
                adminUser.setEnabled(true);
                // Admin initial avec mustChangePassword=true pour sécurité (changement forcé à 1re connexion)
                adminUser.setMustChangePassword(true);

                userService.saveUser(adminUser);
            } else {
                // Si l'utilisateur existe déjà en base, réinitialiser son mot de passe
                String adminPassword = System.getenv("ADMIN_PASSWORD");
                if (adminPassword == null || adminPassword.isEmpty()) {
                    adminPassword = "admin123";
                }
                userService.resetAdminPassword(adminPassword);
            }
        };
    }

    /**
     * Crée un utilisateur CORDO avec périmètre défini par rootNodeId
     */
    public void createCordoUser(String username, String password, Long rootNodeId) {
        // Créer ou récupérer le rôle CORDO
        Role cordoRole = roleRepository.findByName("CORDO")
            .orElseGet(() -> roleRepository.save(new Role("CORDO")));
        
        // Mettre à jour le rôle avec le rootNodeId
        cordoRole.setRootNodeId(rootNodeId);
        roleRepository.save(cordoRole);

        Set<Role> roles = new HashSet<>();
        roles.add(cordoRole);

        User user = userService.createUser(username, password, java.util.Set.of("CORDO"));
        
        // La permission CORDO avec rootNodeId sera gérée par AuthorizationService
    }

    /**
     * Crée un utilisateur VIEWER avec périmètre défini par rootNodeId
     */
    public void createViewerUser(String username, String password, Long rootNodeId) {
        // Créer ou récupérer le rôle VIEWER
        Role viewerRole = roleRepository.findByName("VIEWER")
            .orElseGet(() -> roleRepository.save(new Role("VIEWER")));
        
        // Mettre à jour le rôle avec le rootNodeId
        viewerRole.setRootNodeId(rootNodeId);
        roleRepository.save(viewerRole);

        Set<Role> roles2 = new HashSet<>();
        roles2.add(viewerRole);

        User user2 = userService.createUser(username, password, java.util.Set.of("VIEWER"));
        
        // La permission VIEWER avec rootNodeId sera gérée par AuthorizationService
    }
}