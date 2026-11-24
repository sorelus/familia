package com.familytree.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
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
        return "admin/persons";
    }

    @GetMapping("/marriages")
    public String marriagesList(Model model, Authentication authentication) {
        // Vérification que l'utilisateur est authentifié
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Gestion des Mariages");
        return "admin/marriages";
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
