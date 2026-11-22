package com.familytree.controller;

import com.familytree.model.Person;
import com.familytree.service.AuthorizationService;
import com.familytree.service.GraphService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/graph")
public class GraphController {
    
    @Autowired
    private GraphService graphService;
    
    @Autowired
    private AuthorizationService authorizationService;

    /**
     * Affiche la vue principale du graphe avec un nœud racine minimal (père et mère)
     */
    @GetMapping
    public String showGraph(Model model) {
        // Pour l'exemple, on affiche un nœud de base : père et mère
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
            if (person.getGender() == com.familytree.model.Gender.FEMME) {
                model.addAttribute("children", graphService.getChildrenOfPerson(id));
        }
        
            // Récupérer les mariages si c'est un homme
            if (person.getGender() == com.familytree.model.Gender.HOMME) {
                model.addAttribute("marriages", graphService.getMarriagesOfPerson(id));
    }
        } else {
            model.addAttribute("error", "Personne non trouvée");
        }

        return "graph-person-detail";
    }

    /**
     * Récupère les données pour la vue progressive (AJAX)
     */
    @GetMapping("/progressive/{id}")
    @ResponseBody
    public Map<String, Object> getProgressiveView(@PathVariable Long id) {
        return graphService.getProgressiveView(id);
}
}
