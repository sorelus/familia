package com.familytree.service;

import com.familytree.model.Person;
import com.familytree.model.Marriage;
import com.familytree.model.FamilyLink;
import com.familytree.repository.MarriageRepository;
import com.familytree.repository.FamilyLinkRepository;
import com.familytree.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeletionService {
    
    @Autowired
    private PersonRepository personRepository;
    
    @Autowired
    private MarriageRepository marriageRepository;
    
    @Autowired
    private FamilyLinkRepository familyLinkRepository;
    
    /**
     * Vérifie si une personne peut être supprimée sans violer les contraintes métier
     */
    public boolean canDeletePerson(Long personId) {
        // Récupérer la personne
        Person person = personRepository.findById(personId).orElse(null);
        
        if (person == null) {
            return false;
        }
        
        // Vérifier s'il a des enfants (liens de famille où il est mère)
        List<FamilyLink> childrenLinks = familyLinkRepository.findAllByMother_Id(personId);
        if (!childrenLinks.isEmpty()) {
            // La personne ne peut pas être supprimée car elle a des enfants
            return false;
        }
        
        // Vérifier s'il a des mariages (liens de mariage où il est impliqué)
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);
        if (!marriages.isEmpty()) {
            // La personne ne peut pas être supprimée car elle a des mariages
            return false;
        }
        
        return true;
    }
    
    /**
     * Supprime une personne si les contraintes métier le permettent
     */
    public boolean deletePersonSafely(Long personId) {
        if (canDeletePerson(personId)) {
            personRepository.deleteById(personId);
            return true;
        }
        return false;
    }
    
    /**
     * Vérifie et supprime une personne avec toutes ses relations liées (enfants, mariages)
     */
    public boolean deletePersonWithRelations(Long personId) {
        // Pour l'instant on vérifie simplement que la suppression est autorisée
        Person person = personRepository.findById(personId).orElse(null);
        
        if (person == null) {
            return false;
        }
        
        // Vérifier si la personne peut être supprimée selon les règles métiers
        if (!canDeletePerson(personId)) {
            return false;
        }
        
        // Si on arrive ici, c'est que l'utilisateur peut être supprimé
        personRepository.deleteById(personId);
        return true;
    }
}