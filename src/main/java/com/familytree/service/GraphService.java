package com.familytree.service;

import com.familytree.model.Person;
import com.familytree.model.Marriage;
import com.familytree.model.FamilyLink;
import com.familytree.dto.PersonDTO;
import com.familytree.dto.MarriageDTO;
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
    public List<Person> getChildrenOfPerson(Long motherId) {
        List<FamilyLink> links = familyLinkRepository.findAllByMother_Id(motherId);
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
     * Récupère l'arborescence complète à partir d'un nœud racine avec détection de cycle
     */
    public Map<String, Object> getFamilyTree(Long rootNodeId) {
        Person rootPerson = personRepository.findById(rootNodeId).orElse(null);
        if (rootPerson == null) {
            return Collections.emptyMap();
        }

        // Structure de base pour l'arbre
        Map<String, Object> treeData = new HashMap<>();
        treeData.put("root", rootPerson);
        treeData.put("rootId", rootNodeId);

        // Récupération des enfants
        List<Person> children = getChildrenOfPerson(rootNodeId);
        treeData.put("children", children);

        return treeData;
    }

    /**
     * Récupère la sous-arborescence avec détection de cycle (anti-boucle)
     */
    public Map<String, Object> getSubtreeWithCycleDetection(Long rootNodeId) {
        Set<Long> visitedNodes = new HashSet<>();  // Pour éviter les boucles
        
        return buildTreeRecursive(rootNodeId, visitedNodes);
    }

    /**
     * Récupère la sous-arborescence complète avec détection de cycle
     */
    public Map<String, Object> getCompleteSubtree(Long rootNodeId) {
        Set<Long> visitedNodes = new HashSet<>();
        Person rootPerson = personRepository.findById(rootNodeId).orElse(null);
        
        if (rootPerson == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> result = buildCompleteTreeRecursive(rootNodeId, visitedNodes, rootPerson);
        result.put("rootId", rootNodeId);
        return result;
    }

    /**
     * Récupère les données pour la vue progressive (AJAX) avec DTOs
     */
    public Map<String, Object> getProgressiveView(Long personId) {
        PersonDTO person = convertToDTO(personRepository.findById(personId).orElse(null));
        
        if (person == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> viewData = new HashMap<>();
        viewData.put("person", person);

        // Si c'est une FEMME, récupérer les enfants
        if ("FEMME".equals(person.getGender())) {
            List<PersonDTO> children = getChildrenOfPersonAsDTOs(personId);
            viewData.put("children", children);
        }

        // Si c'est un HOMME, récupérer ses mariages et éventuellement les conjoints
        if ("HOMME".equals(person.getGender())) {
            List<MarriageDTO> marriages = getMarriagesOfPersonAsDTOs(personId);
            viewData.put("marriages", marriages);

            // Pour chaque mariage, on récupère le conjoint et ses enfants si c'est une FEMME
            List<PersonDTO> spouses = new ArrayList<>();
            for (MarriageDTO marriage : marriages) {
                if (marriage.getSpouse() != null) {
                    spouses.add(marriage.getSpouse());
                }
            }
            viewData.put("spouses", spouses);
        }

        return viewData;
    }

    /**
     * Convertit une Person en PersonDTO
     */
    private PersonDTO convertToDTO(Person person) {
        if (person == null) {
            return null;
        }

        PersonDTO dto = new PersonDTO();
        dto.setId(person.getId());
        dto.setFirstName(person.getFirstName());
        dto.setLastName(person.getLastName());
        dto.setBirthDate(person.getBirthDate());
        dto.setCity(person.getCity());
        dto.setGender(person.getGender() != null ? person.getGender().name() : "HOMME");
        dto.setMustChangePassword(person.getMustChangePassword());

        return dto;
    }

    /**
     * Récupère les enfants d'une personne et les convertit en DTOs
     */
    private List<PersonDTO> getChildrenOfPersonAsDTOs(Long motherId) {
        List<Person> children = getChildrenOfPerson(motherId);
        List<PersonDTO> dtoList = new ArrayList<>();

        for (Person child : children) {
            dtoList.add(convertToDTO(child));
        }

        return dtoList;
    }

    /**
     * Récupère les mariages d'une personne et les convertit en DTOs
     */
    private List<MarriageDTO> getMarriagesOfPersonAsDTOs(Long personId) {
        List<Marriage> marriages = marriageRepository.findAllByPerson_id(personId);
        List<MarriageDTO> dtoList = new ArrayList<>();

        for (Marriage marriage : marriages) {
            MarriageDTO dto = new MarriageDTO();
            dto.setId(marriage.getId());
            
            PersonDTO personDto = convertToDTO(marriage.getPerson());
            dto.setPerson(personDto);
            
            PersonDTO spouseDto = convertToDTO(marriage.getSpouse());
            dto.setSpouse(spouseDto);
            
            dto.setMarriageDate(marriage.getMarriageDate());
            
            dtoList.add(dto);
        }

        return dtoList;
    }

    /**
     * Méthode récursive pour construire l'arbre complet avec détection de cycle
     */
    private Map<String, Object> buildCompleteTreeRecursive(Long nodeId, Set<Long> visitedNodes, Person rootPerson) {
        // Vérification anti-boucle - on suit uniquement la descendance (mère -> enfants)
        if (visitedNodes.contains(nodeId)) {
            return Collections.emptyMap();  // Ignorer les cycles au lieu de lancer une exception
        }
        
        visitedNodes.add(nodeId);
        
        Person person = personRepository.findById(nodeId).orElse(null);
        if (person == null) {
            return Collections.emptyMap();
        }

        // Structure de base pour le nœud
        Map<String, Object> nodeData = new HashMap<>();
        nodeData.put("id", person.getId());
        nodeData.put("name", person.getFullName());
        nodeData.put("firstName", person.getFirstName());
        nodeData.put("lastName", person.getLastName());
        nodeData.put("birthDate", person.getBirthDate());
        nodeData.put("city", person.getCity());
        nodeData.put("gender", person.getGender() != null ? person.getGender().name() : "HOMME");

        // Récupérer les enfants via FamilyLink (mère-enfant uniquement) - c'est le seul lien descendant
        List<Person> children = getChildrenOfPerson(nodeId);
        
        if (!children.isEmpty()) {
            nodeData.put("children", new ArrayList<>());
            for (Person child : children) {
                Map<String, Object> childNode = buildCompleteTreeRecursive(child.getId(), visitedNodes, rootPerson);
                if (!childNode.isEmpty()) {  // Ne pas ajouter les nœuds en cycle
                    ((List<Map<String, Object>>)nodeData.get("children")).add(childNode);
                }
            }
        }

        return nodeData;
    }

    /**
     * Méthode récursive pour construire l'arbre simple (ancienne méthode, gardée pour compatibilité)
     */
    private Map<String, Object> buildTreeRecursive(Long nodeId, Set<Long> visitedNodes) {
        // Vérification anti-boucle
        if (visitedNodes.contains(nodeId)) {
            return Collections.emptyMap();  // Ignorer les cycles
        }
        
        visitedNodes.add(nodeId);
        
        Person person = personRepository.findById(nodeId).orElse(null);
        if (person == null) {
            return Collections.emptyMap();
        }

        // Structure de base pour le nœud
        Map<String, Object> nodeData = new HashMap<>();
        nodeData.put("id", person.getId());
        nodeData.put("name", person.getFullName());
        nodeData.put("firstName", person.getFirstName());
        nodeData.put("lastName", person.getLastName());
        nodeData.put("birthDate", person.getBirthDate());
        nodeData.put("city", person.getCity());
        nodeData.put("gender", person.getGender() != null ? person.getGender().name() : "HOMME");

        // Récupérer les enfants via FamilyLink (mère-enfant uniquement)
        List<Person> children = getChildrenOfPerson(nodeId);
        
        if (!children.isEmpty()) {
            nodeData.put("children", new ArrayList<>());
            for (Person child : children) {
                Map<String, Object> childNode = buildTreeRecursive(child.getId(), visitedNodes);
                ((List<Map<String, Object>>)nodeData.get("children")).add(childNode);
            }
        }

        return nodeData;
    }

    /**
     * Récupère tous les membres de la famille pour le graphe complet (Cytoscape.js)
     */
    public Map<String, Object> getAllFamilyMembers() {
        List<Person> allPersons = personRepository.findAll();
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();

        // Créer les nœuds pour chaque personne
        for (Person person : allPersons) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "person_" + person.getId());
            node.put("label", person.getFullName());
            node.put("firstName", person.getFirstName());
            node.put("lastName", person.getLastName());
            node.put("gender", person.getGender() != null ? person.getGender().name() : "HOMME");
            node.put("birthDate", person.getBirthDate());
            node.put("city", person.getCity());
            
            // Couleur selon le genre (utilisation de .name() pour l'enum)
            if ("FEMME".equals(person.getGender().name())) {
                node.put("style", "background-color: #4CAF50; border-color: #2E7D32;");
            } else {
                node.put("style", "background-color: #2196F3; border-color: #1565C0;");
            }
            
            nodes.add(node);
        }

        // Créer les arêtes pour les relations parent-enfant
        List<FamilyLink> familyLinks = familyLinkRepository.findAll();
        for (FamilyLink link : familyLinks) {
            if (link.getMother() != null && link.getChild() != null) {
                Map<String, Object> edge = new HashMap<>();
                edge.put("id", "edge_" + link.getId());
                edge.put("source", "person_" + link.getMother().getId());
                edge.put("target", "person_" + link.getChild().getId());
                edge.put("label", "enfant");
                edge.put("style", "line-color: #999; width: 2px;");
                edges.add(edge);
            }
        }

        // Ajouter les arêtes pour les mariages
        List<Marriage> marriages = marriageRepository.findAll();
        for (Marriage marriage : marriages) {
            if (marriage.getPerson() != null && marriage.getSpouse() != null) {
                Map<String, Object> edge = new HashMap<>();
                String personId = "person_" + marriage.getPerson().getId();
                String spouseId = "person_" + marriage.getSpouse().getId();
                
                // Éviter les doublons
                boolean exists = edges.stream()
                    .anyMatch(e -> 
                        (e.get("source").equals(personId) && e.get("target").equals(spouseId)) ||
                        (e.get("source").equals(spouseId) && e.get("target").equals(personId))
                    );
                
                if (!exists) {
                    edge.put("id", "marriage_" + marriage.getId());
                    edge.put("source", personId);
                    edge.put("target", spouseId);
                    edge.put("label", "mariage");
                    edge.put("style", "line-color: #FF5722; width: 3px;");
                    edge.put("edgeType", "marriage"); // Type d'arête pour le style
                    edges.add(edge);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("nodes", nodes);
        result.put("edges", edges);
        return result;
    }
}