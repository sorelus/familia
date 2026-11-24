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

    @Autowired
    private PasswordEncoder passwordEncoder;
    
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

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRoles().stream().map(role -> "ROLE_" + role.getName()).toArray(String[]::new))
                .build();
    }
    
    public User saveUser(User user) {
        // Encoder le mot de passe avant de sauvegarder
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
    }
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
    
        User user = new User(username, password, roles);
        return saveUser(user);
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
        Optional<User> userOpt = getUserById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Réinitialisation du mot de passe par défaut et activation du changement obligatoire
            user.setPassword("defaultPassword123!"); // Mot de passe par défaut - à améliorer
            // Vous pouvez aussi ajouter un champ mustChangePassword = true ici si nécessaire
            saveUser(user);
        } else {
            throw new RuntimeException("Utilisateur non trouvé: " + userId);
        }
    }
}
