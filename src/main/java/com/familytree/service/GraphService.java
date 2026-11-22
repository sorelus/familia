package com.familytree.service;

import com.familytree.model.Person;
import com.familytree.model.Marriage;
import com.familytree.model.FamilyLink;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.MarriageRepository;
import com.familytree.repository.FamilyLinkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GraphService {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private MarriageRepository marriageRepository;

    @Autowired
    private FamilyLinkRepository familyLinkRepository;

    /**
     * Récupère un nœud (Person) avec ses relations pour la vue graphique
     */
    public Person getPersonWithRelations(Long personId) {
        return personRepository.findById(personId).orElse(null);
    }

    /**
     * Récupère les enfants d'une personne donnée (via FamilyLink)
     */
    public List<Person> getChildrenOfPerson(Long personId) {
        List<FamilyLink> links = familyLinkRepository.findAllByMother_Id(personId);
        List<Person> children = new ArrayList<>();

        for (FamilyLink link : links) {
            if (link.getChild() != null) {
                children.add(link.getChild());
            }
        }

        return children;
    }

    /**
     * Récupère les mariages d'une personne donnée
     */
    public List<Marriage> getMarriagesOfPerson(Long personId) {
        return marriageRepository.findAllByPerson_id(personId);
    }

    /**
     * Récupère le conjoint d'une personne (si c'est un HOMME, on récupère la FEMME)
     */
    public Person getSpouseOfPerson(Long personId) {
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);

        if (!marriages.isEmpty()) {
            Marriage marriage = marriages.get(0); // Pour simplifier, on prend le premier mariage
            return marriage.getSpouse();
        }

        return null;
    }

    /**
     * Récupère l'arborescence complète à partir d'un nœud racine
     */
    public Map<String, Object> getFamilyTree(Long rootNodeId) {
        Person rootPerson = personRepository.findById(rootNodeId).orElse(null);
        if (rootPerson == null) {
            return Collections.emptyMap();
        }

        // Structure de base pour l'arbre
        Map<String, Object> treeData = new HashMap<>();
        treeData.put("root", rootPerson);

        // Récupération des relations
        List<Person> children = getChildrenOfPerson(rootNodeId);
        treeData.put("children", children);

        return treeData;
    }

    /**
     * Récupère les personnes liées à partir d'un nœud spécifique pour la vue progressive
     */
    public Map<String, Object> getProgressiveView(Long personId) {
        Person person = personRepository.findById(personId).orElse(null);
        if (person == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> viewData = new HashMap<>();
        viewData.put("person", person);

        // Si c'est une FEMME, récupérer les enfants
        if (person.getGender() == com.familytree.model.Gender.FEMME) {
            List<Person> children = getChildrenOfPerson(personId);
            viewData.put("children", children);
        }

        // Si c'est un HOMME, récupérer ses mariages et éventuellement les conjoints
        if (person.getGender() == com.familytree.model.Gender.HOMME) {
            List<Marriage> marriages = getMarriagesOfPerson(personId);
            viewData.put("marriages", marriages);

            // Pour chaque mariage, on récupère le conjoint et ses enfants si c'est une FEMME
            List<Person> spouses = new ArrayList<>();
            for (Marriage marriage : marriages) {
                if (marriage.getSpouse() != null) {
                    spouses.add(marriage.getSpouse());
                }
            }
            viewData.put("spouses", spouses);
        }

        return viewData;
    }
}