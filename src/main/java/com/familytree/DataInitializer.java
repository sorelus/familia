package com.familytree;

import com.familytree.model.*;
import org.springframework.stereotype.Component;

import com.familytree.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Initialiseur automatique des données de base au démarrage de l'application.
 * Crée :
 * - Le compte administrateur initial (si n'existe pas déjà)
 * - La base de données initiale avec un couple père/mère et leurs enfants (pour la vue épurée)
 */
@Configuration
@Component("dataInitializer")
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private MarriageRepository marriageRepository;

    @Autowired
    private FamilyLinkRepository familyLinkRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Mots de passe par défaut (peuvent être configurés via variables d'environnement)
    public static String ADMIN_DEFAULT_PASSWORD = System.getenv("ADMIN_DEFAULT_PASSWORD") != null 
            ? System.getenv("ADMIN_DEFAULT_PASSWORD") 
            : "admin123!";

    public static String DEFAULT_USER_PASSWORD = System.getenv("DEFAULT_PASSWORD") != null 
            ? System.getenv("DEFAULT_PASSWORD") 
            : "default123!";

    @Override
    public void run(String... args) {
        System.out.println("========== Initialisation de l'application familia ==========");

        // 1. Créer le rôle ADMIN si n'existe pas
        Optional<Role> optionalAdminRole = roleRepository.findByName("ADMIN");
        Role adminRole = optionalAdminRole.orElse(null);
        if (adminRole == null) {
            adminRole = new Role("ADMIN");
            roleRepository.save(adminRole);
            System.out.println("✓ Rôle ADMIN créé.");
        }

        // 2. Créer le compte administrateur initial si n'existe pas déjà
        Optional<User> optionalAdminUser = userRepository.findByUsername("admin");
        User adminUser = optionalAdminUser.orElse(null);
        if (adminUser == null) {
            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            
            adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode(ADMIN_DEFAULT_PASSWORD));
            adminUser.setEnabled(true);
            adminUser.setMustChangePassword(true);  // Force le changement à la première connexion
            adminUser.setRoles(roles);
            
            userRepository.save(adminUser);
            System.out.println("✓ Compte administrateur créé (admin / " + ADMIN_DEFAULT_PASSWORD + ").");
        } else {
            System.out.println("✓ Compte administrateur déjà existant.");
        }

        // 3. Créer la famille initiale pour la vue épurée (si aucune personne n'existe)
        if (personRepository.count() == 0) {
            createInitialFamily();
        } else {
            System.out.println("✓ Données familiales déjà présentes (" + personRepository.count() + " personnes).");
        }

        System.out.println("==========================================");
    }

    /**
     * Crée une famille initiale simple : Père et Mère (pour la vue épurée du graphe)
     */
    private void createInitialFamily() {
        try {
            // Créer le père (HOMME)
            Person father = new Person();
            father.setFirstName("Jean");
            father.setLastName("Dupont");
            father.setBirthDate(LocalDate.of(1965, 5, 15));
            father.setCity("Paris");
            father.setGender(Gender.HOMME);
            personRepository.save(father);
            System.out.println("✓ Père créé : Jean Dupont (né le " + father.getBirthDate() + " à " + father.getCity() + ")");

            // Créer la mère (FEMME)
            Person mother = new Person();
            mother.setFirstName("Marie");
            mother.setLastName("Dupont");
            mother.setBirthDate(LocalDate.of(1970, 8, 22));
            mother.setCity("Lyon");
            mother.setGender(Gender.FEMME);
            personRepository.save(mother);
            System.out.println("✓ Mère créée : Marie Dupont (née le " + mother.getBirthDate() + " à " + mother.getCity() + ")");

            // Créer le lien de mariage
            Marriage marriage = new Marriage();
            marriage.setPerson(father);
            marriage.setSpouse(mother);
            marriage.setMarriageDate(LocalDate.of(1995, 6, 10));
            marriageRepository.save(marriage);
            System.out.println("✓ Mariage créé le " + marriage.getMarriageDate());

            // Créer des enfants (via FamilyLink - attachés à la mère uniquement)
            Person child1 = new Person();
            child1.setFirstName("Thomas");
            child1.setLastName("Dupont");
            child1.setBirthDate(LocalDate.of(2000, 3, 5));
            child1.setCity("Paris");
            child1.setGender(Gender.HOMME);
            personRepository.save(child1);

            FamilyLink link1 = new FamilyLink();
            link1.setMother(mother);
            link1.setChild(child1);
            familyLinkRepository.save(link1);
            System.out.println("✓ Enfant créé : Thomas Dupont");

            Person child2 = new Person();
            child2.setFirstName("Sophie");
            child2.setLastName("Dupont");
            child2.setBirthDate(LocalDate.of(2003, 11, 18));
            child2.setCity("Lyon");
            child2.setGender(Gender.FEMME);
            personRepository.save(child2);

            FamilyLink link2 = new FamilyLink();
            link2.setMother(mother);
            link2.setChild(child2);
            familyLinkRepository.save(link2);
            System.out.println("✓ Enfant créé : Sophie Dupont");

        } catch (Exception e) {
            System.err.println("⚠ Erreur lors de la création de la famille initiale : " + e.getMessage());
        }
    }
}