package com.familytree.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("title", "Administration");
        return "admin/dashboard";
    }
    
    @GetMapping("/persons")
    public String personsList(Model model) {
        model.addAttribute("title", "Gestion des Personnes");
        return "admin/persons";
    }
    
    @GetMapping("/marriages")
    public String marriagesList(Model model) {
        model.addAttribute("title", "Gestion des Mariages");
        return "admin/marriages";
    }
    
    @GetMapping("/family-links")
    public String familyLinksList(Model model) {
        model.addAttribute("title", "Gestion des Liens Familiaux");
        return "admin/family-links";
    }
}