package com.familytree.service;

import com.familytree.model.Person;
import com.familytree.model.Marriage;
import com.familytree.model.FamilyLink;
import com.familytree.repository.MarriageRepository;
import com.familytree.repository.FamilyLinkRepository;
import com.familytree.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DeletionService {
    
    @Autowired
    private PersonRepository personRepository;
    
    @Autowired
    private MarriageRepository marriageRepository;
    
    @Autowired
    private FamilyLinkRepository familyLinkRepository;
    
    /**
     * Vérifie si une personne a des liens (mariage ou filiation) qui l'empêchent d'être supprimée
     */
    public boolean hasLinks(Long personId) {
        Person person = personRepository.findById(personId).orElse(null);
        if (person == null) {
            return false;
        }

        // Vérifier les mariages
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);
        if (!marriages.isEmpty()) {
            return true;
        }

        // Vérifier les liens familiaux (en tant que mère)
        List<FamilyLink> familyLinks = person.getFamilyLinks();
        if (familyLinks != null && !familyLinks.isEmpty()) {
            return true;
        }

        return false;
    }

    /**
     * Vérifie si une personne peut être supprimée sans violer les contraintes métier
     */
    public boolean canDeletePerson(Long personId) {
        return !hasLinks(personId);
    }
    
    /**
     * Supprime tous les liens d'une personne avant de pouvoir la supprimer
     */
    @Transactional
    public void deleteAllLinks(Long personId) {
        Person person = personRepository.findById(personId).orElse(null);
        if (person == null) {
            throw new RuntimeException("Personne non trouvée : " + personId);
        }

        // Supprimer les mariages
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);
        for (Marriage marriage : marriages) {
            marriageRepository.delete(marriage);
        }

        // Supprimer les liens familiaux (enfants)
        List<FamilyLink> familyLinks = person.getFamilyLinks();
        if (familyLinks != null) {
            for (FamilyLink link : familyLinks) {
                familyLinkRepository.delete(link);
            }
        }
    }

    /**
     * Supprime un lien mère-enfant, ce qui supprime également l'enfant
     */
    @Transactional
    public void deleteMotherChildLink(Long motherId, Long childId) {
        // Vérifier que la mère existe
        Optional<Person> motherOpt = personRepository.findById(motherId);
        if (motherOpt.isEmpty()) {
            throw new RuntimeException("Mère non trouvée : " + motherId);
        }

        Person mother = motherOpt.get();

        // Supprimer le lien et l'enfant associé - utiliser FamilyLinkRepository
        List<FamilyLink> linksToRemove = familyLinkRepository.findAllByMother_Id(motherId)
                .stream()
                .filter(link -> link.getChild().getId().equals(childId))
                .toList();

        for (FamilyLink link : linksToRemove) {
            familyLinkRepository.delete(link);
        }

        // L'enfant sera supprimé via cascade (orphanRemoval = true sur FamilyLink)
    }

    /**
     * Supprime une personne après avoir vérifié qu'elle n'a plus de liens
     */
    @Transactional
    public void deletePerson(Long personId) {
        Person person = personRepository.findById(personId).orElse(null);
        if (person == null) {
            throw new RuntimeException("Personne non trouvée : " + personId);
        }

        // Vérifier qu'il n'y a plus de liens
        if (hasLinks(personId)) {
            throw new RuntimeException(
                "Impossible de supprimer la personne : elle possède encore des liens (mariage ou enfants). " +
                "Supprimez d'abord tous ses liens via l'édition."
            );
        }

        personRepository.deleteById(personId);
    }

    /**
     * Supprime un mariage
     */
    @Transactional
    public void deleteMarriage(Long marriageId) {
        Marriage marriage = marriageRepository.findById(marriageId).orElse(null);
        if (marriage == null) {
            throw new RuntimeException("Mariage non trouvé : " + marriageId);
        }

        marriageRepository.delete(marriage);
    }

    /**
     * Vérifie si une personne est utilisée comme mère dans des liens familiaux
     */
    public boolean isUsedAsMother(Long personId) {
        List<FamilyLink> links = familyLinkRepository.findAllByMother_Id(personId);
        return !links.isEmpty();
    }

    /**
     * Vérifie si une personne est impliquée dans des mariages
     */
    public boolean isInvolvedInMarriages(Long personId) {
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);
        return !marriages.isEmpty();
    }

    /**
     * Récupère le nombre total de liens d'une personne
     */
    public int getLinkCount(Long personId) {
        Person person = personRepository.findById(personId).orElse(null);
        if (person == null) {
            return 0;
        }

        int count = 0;
        
        // Compter les mariages
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);
        count += marriages.size();

        // Compter les liens familiaux
        if (person.getFamilyLinks() != null) {
            count += person.getFamilyLinks().size();
        }

        return count;
    }

    /**
     * Supprime une personne de manière sécurisée après vérification des liens
     */
    @Transactional
    public boolean deletePersonSafely(Long personId) {
        // Vérifier si la suppression est autorisée
        if (!canDeletePerson(personId)) {
            return false;  // La personne a encore des liens - ne peut pas être supprimée
        }

        try {
            // Supprimer la personne (les relations seront gérées par cascade)
            personRepository.deleteById(personId);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la suppression : " + e.getMessage(), e);
        }
    }

    /**
     * Vérifie si une entité peut être supprimée (méthode générique)
     */
    public boolean canDelete(String type, Long id) {
        switch (type.toLowerCase()) {
            case "person":
                return canDeletePerson(id);
            default:
                throw new IllegalArgumentException("Type non supporté : " + type);
        }
    }

    /**
     * Supprime une entité (méthode générique)
     */
    @Transactional
    public void delete(String type, Long id) {
        switch (type.toLowerCase()) {
            case "person":
                deletePersonSafely(id);
                break;
            default:
                throw new IllegalArgumentException("Type non supporté : " + type);
        }
    }
}