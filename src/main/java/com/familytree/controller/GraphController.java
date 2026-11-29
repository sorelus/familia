package com.familytree.controller;

import com.familytree.model.Person;
import com.familytree.service.AuthorizationService;
import com.familytree.service.GraphService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/graph")
public class GraphController {
    
    @Autowired
    private GraphService graphService;
    /**
     * Affiche la vue principale du graphe avec un nœud racine minimal (père et mère)
     */
    @GetMapping()
    public String showGraph(Model model) {
        // Récupérer tous les membres de la famille pour le graphe complet
        Map<String, Object> graphData = graphService.getAllFamilyMembers();
        model.addAttribute("graphData", graphData);
        model.addAttribute("title", "Vue Graphique");
        return "graph";
    }
    /**
     * Affiche les détails d'une personne et ses relations dans la vue graphique
     */
    @GetMapping("/person/{id}")
    public String showPersonDetails(@PathVariable Long id, Model model) {
        Person person = graphService.getPersonWithRelations(id);

        if (person != null) {
            model.addAttribute("person", person);
            model.addAttribute("title", "Détails de la personne");

            // Récupérer les enfants si c'est une mère
            if ("FEMME".equals(person.getGender())) {
                model.addAttribute("children", graphService.getChildrenOfPerson(id));
            }
            
            // Récupérer les mariages si c'est un homme
            if ("HOMME".equals(person.getGender())) {
                model.addAttribute("marriages", graphService.getMarriagesOfPerson(id));
            }
        } else {
            model.addAttribute("error", "Personne non trouvée");
        }

        return "graph-person-detail";
    }

    /**
     * Récupère les données pour la vue progressive (AJAX) avec DTOs
     */
    @GetMapping("/progressive/{id}")
    @ResponseBody
    public Map<String, Object> getProgressiveView(@PathVariable Long id) {
        return graphService.getProgressiveView(id);
    }

    /**
     * Récupère la sous-arborescence complète (dépliement progressif du graphe)
     */
    @GetMapping("/subtree/{id}")
    @ResponseBody
    public Map<String, Object> getSubtree(@PathVariable Long id) {
        try {
            return graphService.getSubtreeWithCycleDetection(id);
        } catch (RuntimeException e) {
            // Cycle détecté - retourne une erreur au client avec le bon type
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Cycle détecté dans l'arborescence");
            return error;
        }
    }

    /**
     * Récupère les enfants d'une personne (pour le dépliement progressif)
     */
    @GetMapping("/children/{id}")
    @ResponseBody
    public java.util.List<Map<String, Object>> getChildren(@PathVariable Long id) {
        try {
            Map<String, Object> subtree = graphService.getSubtreeWithCycleDetection(id);
            return (java.util.List<Map<String, Object>>) subtree.get("children");
        } catch (RuntimeException e) {
            // Cycle détecté - retourne une erreur au client avec le bon type
            java.util.List<Map<String, Object>> errors = new ArrayList<>();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Cycle détecté dans l'arborescence");
            errors.add(error);
            return errors;
        }
    }
}
