package com.familytree.controller;

import com.familytree.service.DeletionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/deletion")
public class DeletionController {
    
    @Autowired
    private DeletionService deletionService;
    
    /**
     * Vérifie si une personne peut être supprimée et affiche un aperçu
     */
    @GetMapping("/check/{personId}")
    public String checkDeletion(@PathVariable Long personId, Model model) {
        // Vérifier si la suppression est autorisée
        boolean canDelete = deletionService.canDeletePerson(personId);
        
        model.addAttribute("personId", personId);
        model.addAttribute("canDelete", canDelete);
        model.addAttribute("title", "Vérification de Suppression");
        
        return "admin/deletion-check";
    }
    
    /**
     * Effectue la suppression d'une personne avec vérification
     */
    @PostMapping("/delete/{personId}")
    public String deletePerson(@PathVariable Long personId) {
        boolean deleted = deletionService.deletePersonSafely(personId);
        
        if (deleted) {
            // Rediriger vers une page de succès ou liste des personnes
            return "redirect:/admin/persons";
        } else {
            // Retourner à la page de vérification avec un message d'erreur
            return "redirect:/admin/deletion/check/" + personId;
        }
    }
}