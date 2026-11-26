package com.familytree.controller;

import com.familytree.dto.PersonDTO;
import com.familytree.dto.MarriageDTO;
import com.familytree.model.Gender;
import com.familytree.model.Marriage;
import com.familytree.model.Person;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.MarriageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private PersonRepository personRepository;
    
    @Autowired
    private MarriageRepository marriageRepository;

    @GetMapping
    public String adminDashboard(Model model, Authentication authentication) {
        // Vérification que l'utilisateur est authentifié
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Administration");
        return "admin/dashboard";
    }
    
    @GetMapping("/persons")
    public String personsList(Model model, Authentication authentication) {
        // Vérification que l'utilisateur est authentifié
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Gestion des Personnes");
        
        // Récupérer la liste de toutes les personnes
        model.addAttribute("persons", personRepository.findAll());
        
        return "admin/persons";
    }

    @GetMapping("/persons/form")
    public String showPersonForm(Model model, Authentication authentication, @RequestParam(value = "id", required = false) Long id) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        PersonDTO personDTO = new PersonDTO();
        
        // Si un ID est fourni, charger la personne existante pour modification
        if (id != null) {
            model.addAttribute("person", personRepository.findById(id)
                .map(Person::toDTO)
                .orElse(personDTO));
        } else {
            model.addAttribute("person", personDTO);
        }
        
        return "admin/person-form";
    }

    @PostMapping("/persons")
    public String createPerson(@RequestParam(required = false) Long id, PersonDTO personDTO, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            // Si c'est une modification, récupérer l'entité existante
            if (id != null) {
                Person existingPerson = personRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Personne non trouvée"));
                
                // Mettre à jour les champs avec les valeurs du DTO
                existingPerson.setLastName(personDTO.getLastName());
                existingPerson.setFirstName(personDTO.getFirstName());
                existingPerson.setBirthDate(personDTO.getBirthDate());
                existingPerson.setCity(personDTO.getCity());
                if (personDTO.getGender() != null) {
                    existingPerson.setGender(Gender.valueOf(personDTO.getGender()));
                }
                
                // Sauvegarder l'entité mise à jour
                personRepository.save(existingPerson);
            } else {
                // Création d'une nouvelle personne
                Person newPerson = new Person();
                newPerson.setLastName(personDTO.getLastName());
                newPerson.setFirstName(personDTO.getFirstName());
                newPerson.setBirthDate(personDTO.getBirthDate());
                newPerson.setCity(personDTO.getCity());
                if (personDTO.getGender() != null) {
                    newPerson.setGender(Gender.valueOf(personDTO.getGender()));
                }
                
                // Sauvegarder la nouvelle personne
                personRepository.save(newPerson);
            }
            
        } catch (Exception e) {
            return "redirect:/admin/persons?error=creation_failed";
        }

        return "redirect:/admin/persons";
    }

    @GetMapping("/persons/delete/{id}")
    public String deletePerson(@PathVariable Long id, Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            personRepository.deleteById(id);
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la suppression");
        }

        return "redirect:/admin/persons";
    }

    @GetMapping("/marriages")
    public String marriagesList(Model model, Authentication authentication) {
        // Vérification que l'utilisateur est authentifié
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Gestion des Mariages");
        
        // Récupérer la liste de tous les mariages
        List<Marriage> marriages = marriageRepository.findAll();
        model.addAttribute("marriages", marriages);
        
        // Récupérer la liste de toutes les personnes pour le formulaire de création
        List<Person> allPersons = personRepository.findAll();
        model.addAttribute("persons", allPersons);
        
        return "admin/marriages";
    }

    @GetMapping("/marriages/form")
    public String showMarriageForm(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        MarriageDTO marriageDTO = new MarriageDTO();
        
        // Récupérer la liste de toutes les personnes pour le dropdown
        List<Person> allPersons = personRepository.findAll();
        model.addAttribute("persons", allPersons);
        
        model.addAttribute("marriage", marriageDTO);
        return "admin/marriage-form";
    }

    @PostMapping("/marriages")
    public String createOrUpdateMarriage(Model model, 
                                         @RequestParam(required = false) Long id, 
                                         @RequestParam(value = "person1Id", required = false) Long person1Id,
                                         @RequestParam(value = "person2Id", required = false) Long person2Id,
                                         @RequestParam(value = "marriageDate", required = false) String marriageDateString,
                                         Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            // Vérifier si les deux personnes sont déjà mariées entre elles
            boolean alreadyMarried = checkIfAlreadyMarried(person1Id, person2Id);
            
            if (alreadyMarried) {
                model.addAttribute("error", "Ces personnes sont déjà mariées entre elles.");
                return "redirect:/admin/marriages";
            }

            // Si c'est une modification, récupérer le mariage existant
            if (id != null) {
                Marriage existingMarriage = marriageRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Mariage non trouvé"));
                
                // Mettre à jour les champs avec les valeurs fournies
                if (person1Id != null && person2Id != null) {
                    Person person1 = personRepository.findById(person1Id)
                        .orElseThrow(() -> new RuntimeException("Personne 1 non trouvée"));
                    Person person2 = personRepository.findById(person2Id)
                        .orElseThrow(() -> new RuntimeException("Personne 2 non trouvée"));
                    
                    existingMarriage.setPerson(person1);
                    existingMarriage.setSpouse(person2);
                }
                
                // Mettre à jour la date si fournie
                if (marriageDateString != null && !marriageDateString.isEmpty()) {
                    existingMarriage.setMarriageDate(LocalDate.parse(marriageDateString));
                }
                
                // Sauvegarder le mariage mis à jour
                marriageRepository.save(existingMarriage);
            } else {
                // Création d'un nouveau mariage
                Marriage newMarriage = new Marriage();
                
                if (person1Id != null && person2Id != null) {
                    Person person1 = personRepository.findById(person1Id)
                        .orElseThrow(() -> new RuntimeException("Personne 1 non trouvée"));
                    Person person2 = personRepository.findById(person2Id)
                        .orElseThrow(() -> new RuntimeException("Personne 2 non trouvée"));
                    
                    newMarriage.setPerson(person1);
                    newMarriage.setSpouse(person2);
                }
                
                // Mettre à jour la date si fournie
                if (marriageDateString != null && !marriageDateString.isEmpty()) {
                    newMarriage.setMarriageDate(LocalDate.parse(marriageDateString));
                }
                
                // Sauvegarder le nouveau mariage
                marriageRepository.save(newMarriage);
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la création du mariage : " + e.getMessage());
            return "redirect:/admin/marriages";
        }

        return "redirect:/admin/marriages";
    }
    
    /**
     * Vérifie si les deux personnes sont déjà mariées
     */
    private boolean checkIfAlreadyMarried(Long person1Id, Long person2Id) {
        if (person1Id == null || person2Id == null) {
            return false;
        }
        
        // Vérifier si la personne 1 est mariée avec la personne 2
        Optional<Marriage> marriage = marriageRepository.findById(person1Id);
        if (marriage.isPresent()) {
            Marriage existingMarriage = marriage.get();
            
            // Si le mariage existe et que les deux personnes sont les mêmes
            if ((existingMarriage.getPerson() != null && existingMarriage.getSpouse() != null)) {
                boolean person1IsHusband = (existingMarriage.getPerson().getId().equals(person1Id));
                boolean person2IsWife = !person1IsHusband; // L'autre personne est la femme
                
                if ((person1IsHusband && existingMarriage.getSpouse() != null && 
                     existingMarriage.getSpouse().getId().equals(person2Id)) ||
                    (!person1IsHusband && existingMarriage.getPerson() != null && 
                     existingMarriage.getPerson().getId().equals(person2Id))) {
                    return true; // Déjà mariés
                }
            }
        }
        
        return false;
    }

    @GetMapping("/marriages/delete/{id}")
    public String deleteMarriage(@PathVariable Long id, Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Marriage marriage = marriageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mariage non trouvé"));
            
            // Supprimer les références dans la table persons avant de supprimer le mariage
            if (marriage.getPerson() != null) {
                marriage.setPerson(null);
                marriageRepository.save(marriage);
            }
            if (marriage.getSpouse() != null) {
                marriage.setSpouse(null);
                marriageRepository.save(marriage);
            }
            
            // Maintenant on peut supprimer le mariage proprement
            marriageRepository.deleteById(id);
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la suppression : " + e.getMessage());
        }

        return "redirect:/admin/marriages";
    }

    @GetMapping("/family-links")
    public String familyLinksList(Model model, Authentication authentication) {
        // Vérification que l'utilisateur est authentifié
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Gestion des Liens Familiaux");
        return "admin/family-links";
    }

    // Méthode pour simuler le changement de contexte utilisateur
    @GetMapping("/context")
    public String setContext() {
        // Cette méthode est un placeholder pour la simulation de contexte
        // En production, cela serait géré par l'authentification et les sessions
        return "redirect:/admin";
    }
}
