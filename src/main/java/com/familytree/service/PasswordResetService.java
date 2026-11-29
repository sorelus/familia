package com.familytree.service;

import com.familytree.model.User;
import com.familytree.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Réinitialise le mot de passe d'un utilisateur avec un mot de passe par défaut
     * Force le changement à la prochaine connexion
     */
    public void resetPassword(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userId));

        // Mot de passe par défaut (à améliorer avec une valeur plus sécurisée)
        String defaultPassword = "default123!";
        
        user.setPassword(passwordEncoder.encode(defaultPassword));
        user.setMustChangePassword(true);
        
        userRepository.save(user);
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur avec un nouveau mot de passe spécifié
     * Force le changement à la prochaine connexion
     */
    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userId));

        // Encoder le nouveau mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(true);
        
        userRepository.save(user);
    }

    /**
     * Force le changement de mot de passe pour un utilisateur spécifique
     */
    public void forcePasswordChange(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userId));

        user.setMustChangePassword(true);
        
        userRepository.save(user);
    }

    /**
     * Vérifie si un utilisateur doit changer son mot de passe à la prochaine connexion
     */
    public boolean mustChangePassword(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userId));

        return user.getMustChangePassword() != null && user.getMustChangePassword();
    }

    /**
     * Désactive le changement forcé de mot de passe (après premier changement)
     */
    @Transactional
    public void clearPasswordChangeFlag(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userId));

        user.setMustChangePassword(false);
        
        userRepository.save(user);
    }
}