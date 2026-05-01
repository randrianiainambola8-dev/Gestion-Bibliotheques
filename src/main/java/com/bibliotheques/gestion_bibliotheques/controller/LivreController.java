package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.model.Livre;
import com.bibliotheques.gestion_bibliotheques.service.LivreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livres")
public class LivreController {

    @Autowired
    private LivreService livreService;

    @GetMapping
    public String liste(Model model, @RequestParam(required = false) String search) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("livres", livreService.searchGlobal(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("livres", livreService.getAllLivres());
        }
        return "livres/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("livre", new Livre());
        return "livres/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@ModelAttribute Livre livre,
                           RedirectAttributes redirectAttributes) {
    // Debug temporaire
    org.springframework.security.core.Authentication auth =
        org.springframework.security.core.context.SecurityContextHolder
            .getContext().getAuthentication();
    System.out.println(">>> USER: " + auth.getName() + " | ROLES: " + auth.getAuthorities());
    try {
        boolean isNouveau = (livre.getIdLivre() == null); // ← vérifier AVANT save
        livreService.saveLivre(livre);
        redirectAttributes.addFlashAttribute("success",
            isNouveau ? "Livre ajouté avec succès !" : "Livre modifié avec succès !");
    } catch (org.springframework.dao.DataIntegrityViolationException e) {
        redirectAttributes.addFlashAttribute("error",
            "Cet ISBN existe déjà ! Veuillez utiliser un ISBN différent.");
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error",
            "Erreur : " + e.getMessage());
    }
    return "redirect:/livres";
}

    @GetMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("livre", livreService.getLivreById(id));
        return "livres/formulaire";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
         try {
        livreService.deleteLivre(id);
        redirectAttributes.addFlashAttribute("success",
            "Livre supprimé avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/livres";
    }
}