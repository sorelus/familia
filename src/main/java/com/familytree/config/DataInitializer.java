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
                
                // Create the default admin user with password "admin123"
                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123"));
                adminUser.setRoles(roles);
                
                userService.saveUser(adminUser);
            }
        };
    }
}