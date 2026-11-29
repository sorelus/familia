package com.familytree.repository;

import com.familytree.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    
    // Méthodes personnalisées pour recherche flexible
    Optional<User> findByUsernameIgnoreCase(String username);
    
    // Nouvelle méthode pour retrouver un utilisateur par son rootNodeId (utile pour les CORDO/VIEWER)
    List<User> findByRootNodeId(Long rootNodeId);
}