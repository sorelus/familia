package com.familytree.controller;

import com.familytree.service.DeletionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/deletion")
public class DeletionController {
    
    @Autowired(required = false)
    private DeletionService deletionService;

    /**
     * Page de vérification avant suppression (contrôle des permissions et dépendances)
     */
    @GetMapping("/check/{type}/{id}")
    public String checkDeletion(@PathVariable String type,
                               @PathVariable Long id,
                               Model model,
                               Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Vérifier si le service de suppression est disponible
        if (deletionService == null) {
            model.addAttribute("error", "Service de suppression non disponible");
            return "admin/deletion-check";
        }

        try {
            boolean canDelete = deletionService.canDelete(type, id);
            
            if (canDelete) {
                model.addAttribute("type", type);
                model.addAttribute("id", id);
                model.addAttribute("canDelete", true);
                
                // Récupérer les informations pour afficher
                String entityName = getEntityName(type);
                model.addAttribute("entityName", entityName);
                model.addAttribute("entityId", id);
            } else {
                model.addAttribute("error", "Impossible de supprimer cet élément. Il est utilisé dans des relations.");
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la vérification : " + e.getMessage());
        }

        return "admin/deletion-check";
    }

    /**
     * Effectuer la suppression avec vérifications préalables
     */
    @PostMapping("/delete/{type}/{id}")
    public String delete(@PathVariable String type,
                        @PathVariable Long id,
                        Model model,
                        Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Vérification que l'utilisateur a le droit de supprimer
        boolean isAdminOrCordo = false;
        if ("ADMIN".equals(authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse(null))) {
            isAdminOrCordo = true;
        } else if ("CORDO".equals(authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse(null))) {
            isAdminOrCordo = true;
        }

        if (!isAdminOrCordo) {
            model.addAttribute("error", "Seuls les administrateurs peuvent supprimer des éléments.");
            return "redirect:/admin";
        }

        // Vérifier si le service de suppression est disponible
        if (deletionService == null) {
            model.addAttribute("error", "Service de suppression non disponible");
            return "redirect:/admin/deletion/check/" + type + "/" + id;
        }

        try {
            boolean canDelete = deletionService.canDelete(type, id);
            
            if (!canDelete) {
                model.addAttribute("error", "Impossible de supprimer cet élément. Il est utilisé dans des relations.");
                return "redirect:/admin/deletion/check/" + type + "/" + id;
            }

            // Effectuer la suppression
            deletionService.delete(type, id);

        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la suppression : " + e.getMessage());
        }

        return "redirect:/admin";
    }

    /**
     * Récupère le nom affiché pour une entité donnée
     */
    private String getEntityName(String type) {
        switch (type.toLowerCase()) {
            case "person":
                return "Personne";
            case "marriage":
                return "Mariage";
            default:
                return type;
        }
    }
}