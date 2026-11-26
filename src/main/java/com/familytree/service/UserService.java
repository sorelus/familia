package com.familytree.service;

import com.familytree.model.Role;
import com.familytree.model.User;
import com.familytree.repository.RoleRepository;
import com.familytree.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private PasswordResetService passwordResetService;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé: " + username));

        // Vérifier si le mot de passe doit être changé à la prochaine connexion
        if (user.getMustChangePassword() != null && user.getMustChangePassword()) {
        //    throw new RuntimeException("Veuillez changer votre mot de passe avant de continuer");
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRoles().stream().map(role -> "ROLE_" + role.getName()).toArray(String[]::new))
                .build();
    }
    
    public User saveUser(User user) {
        // Encoder le mot de passe avant de sauvegarder si passwordEncoder est disponible
        // ET si le mot de passe n'est pas déjà encodé (début par $2a$ ou $2b$ pour BCrypt)
        if (passwordEncoder != null && user.getPassword() != null && !user.getPassword().isEmpty()) {
            String pwd = user.getPassword();
            // Vérifier si le mot de passe est déjà encodé en BCrypt (commence par $2a$, $2b$ ou $2y$)
            if (!pwd.startsWith("$2a$") && !pwd.startsWith("$2b$") && !pwd.startsWith("$2y$")) {
                user.setPassword(passwordEncoder.encode(pwd));
            }
        }
        
        // Définir les timestamps si non définis
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDateTime.now());
        }
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Crée un nouvel utilisateur avec les rôles spécifiés
     */
    @Transactional
    public User createUser(String username, String password, Set<String> roleNames) {
        if (existsByUsername(username)) {
            throw new RuntimeException("Nom d'utilisateur déjà utilisé: " + username);
        }
        
        // Convertir les noms de rôles en objets Role
        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            Optional<Role> roleOpt = roleRepository.findByName(roleName);
            if (roleOpt.isPresent()) {
                roles.add(roleOpt.get());
            } else {
                // Créer un nouveau rôle s'il n'existe pas
                Role newRole = new Role(roleName);
                Role savedRole = roleRepository.save(newRole);
                roles.add(savedRole);
            }
        }
    
        User user = new User();
        user.setUsername(username);
        // Ne pas encoder ici - l'encodage sera fait par saveUser() qui détecte le hash BCrypt existant
        user.setPassword(password);
        user.setRoles(roles);
        
        // Définir les timestamps
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    /**
     * Ajoute un rôle à un utilisateur existant
     */
    public void addRoleToUser(String username, String roleName) {
        Optional<User> userOpt = getUserByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Trouver ou créer le rôle
            Optional<Role> roleOpt = roleRepository.findByName(roleName);
            Role role;
            if (roleOpt.isPresent()) {
                role = roleOpt.get();
            } else {
                role = roleRepository.save(new Role(roleName));
            }

            Set<Role> roles = user.getRoles();
            if (roles == null) {
                roles = new HashSet<>();
            }
            roles.add(role);
            user.setRoles(roles);
            saveUser(user);
        } else {
            throw new RuntimeException("Utilisateur non trouvé: " + username);
        }
    }

    /**
     * Supprime un rôle d'un utilisateur existant
     */
    public void removeRoleFromUser(String username, String roleName) {
        Optional<User> userOpt = getUserByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Set<Role> roles = user.getRoles();
            if (roles != null) {
                roles.removeIf(role -> role.getName().equals(roleName));
                user.setRoles(roles);
                saveUser(user);
            }
        } else {
            throw new RuntimeException("Utilisateur non trouvé: " + username);
        }
    }

    // Méthode pour réinitialiser le mot de passe d'un utilisateur
    public void resetPassword(Long userId) {
        passwordResetService.resetPassword(userId);
    }

    /**
     * Force le changement de mot de passe pour un utilisateur
     */
    public void forcePasswordChange(Long userId) {
        passwordResetService.forcePasswordChange(userId);
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur (pour les comptes existants en base)
     */
    @Transactional
    public void resetUserPassword(Long userId, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Encoder le nouveau mot de passe
            if (passwordEncoder != null && !newPassword.isEmpty()) {
                user.setPassword(passwordEncoder.encode(newPassword));
            } else {
                user.setPassword(null);
            }
            userRepository.save(user);
        } else {
            throw new RuntimeException("Utilisateur non trouvé : " + userId);
        }
    }

    /**
     * Réinitialise le mot de passe du compte admin en base (à appeler après build)
     */
    @Transactional
    public void resetAdminPassword(String newPassword) {
        Optional<User> adminOpt = userRepository.findByUsername("admin");
        if (adminOpt.isPresent()) {
            User admin = adminOpt.get();
            // Encoder le nouveau mot de passe
            if (passwordEncoder != null && !newPassword.isEmpty()) {
                admin.setPassword(passwordEncoder.encode(newPassword));
            } else {
                admin.setPassword(null);
            }
            userRepository.save(admin);
        } else {
            throw new RuntimeException("Compte admin non trouvé en base de données");
        }
    }

    /**
     * Vérifie si un utilisateur doit changer son mot de passe
     */
    public boolean mustChangePassword(Long userId) {
        return passwordResetService.mustChangePassword(userId);
    }

    /**
     * Désactive le flag mustChangePassword après premier changement
     */
    @Transactional
    public void clearPasswordChangeFlag(Long userId) {
        passwordResetService.clearPasswordChangeFlag(userId);
    }
}
