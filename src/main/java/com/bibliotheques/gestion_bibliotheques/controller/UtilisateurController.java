package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.model.Utilisateur;
import com.bibliotheques.gestion_bibliotheques.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/utilisateurs")
public class UtilisateurController {

    @Autowired
    private UtilisateurService utilisateurService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.getAllUtilisateurs());
        return "utilisateurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        return "utilisateurs/formulaire";
    }

    @GetMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("utilisateur", utilisateurService.getById(id));
        return "utilisateurs/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@ModelAttribute Utilisateur utilisateur,
                               RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.saveUtilisateur(utilisateur);
            redirectAttributes.addFlashAttribute("success", "Utilisateur sauvegardé !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/utilisateurs";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.deleteUtilisateur(id);
            redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/utilisateurs";
    }

    // ✅ ADMIN : reset mot de passe d'un utilisateur
    @GetMapping("/reset-password/{id}")
    public String resetPasswordForm(@PathVariable Long id, Model model) {
        model.addAttribute("utilisateur", utilisateurService.getById(id));
        return "utilisateurs/reset-password";
    }

    @PostMapping("/reset-password/{id}")
    public String resetPassword(@PathVariable Long id,
                                 @RequestParam String nouveauMotDePasse,
                                 @RequestParam String confirmation,
                                 RedirectAttributes redirectAttributes) {
        if (!nouveauMotDePasse.equals(confirmation)) {
            redirectAttributes.addFlashAttribute("error",
                "Les mots de passe ne correspondent pas !");
            return "redirect:/utilisateurs/reset-password/" + id;
        }
        if (nouveauMotDePasse.length() < 6) {
            redirectAttributes.addFlashAttribute("error",
                "Le mot de passe doit avoir au moins 6 caractères !");
            return "redirect:/utilisateurs/reset-password/" + id;
        }
        try {
            utilisateurService.resetPassword(id, nouveauMotDePasse);
            redirectAttributes.addFlashAttribute("success", "Mot de passe réinitialisé !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/utilisateurs";
    }

    // ✅ Profil : l'utilisateur connecté change son propre mot de passe
    @GetMapping("/mon-profil")
    public String monProfil(Authentication auth, Model model) {
        model.addAttribute("utilisateur",
            utilisateurService.getByUsername(auth.getName()));
        return "utilisateurs/mon-profil";
    }

    @PostMapping("/changer-mot-de-passe")
    public String changerMotDePasse(Authentication auth,
                                     @RequestParam String ancienMotDePasse,
                                     @RequestParam String nouveauMotDePasse,
                                     @RequestParam String confirmation,
                                     RedirectAttributes redirectAttributes) {
        if (!nouveauMotDePasse.equals(confirmation)) {
            redirectAttributes.addFlashAttribute("error",
                "Les nouveaux mots de passe ne correspondent pas !");
            return "redirect:/utilisateurs/mon-profil";
        }
        if (nouveauMotDePasse.length() < 6) {
            redirectAttributes.addFlashAttribute("error",
                "Le mot de passe doit avoir au moins 6 caractères !");
            return "redirect:/utilisateurs/mon-profil";
        }
        try {
            utilisateurService.changerMotDePasse(
                auth.getName(), ancienMotDePasse, nouveauMotDePasse);
            redirectAttributes.addFlashAttribute("success",
                "Mot de passe changé avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/utilisateurs/mon-profil";
    }
}