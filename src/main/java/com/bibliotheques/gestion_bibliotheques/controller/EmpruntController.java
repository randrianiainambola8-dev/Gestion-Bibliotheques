package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.service.EmpruntService;
import com.bibliotheques.gestion_bibliotheques.service.EtudiantService;
import com.bibliotheques.gestion_bibliotheques.service.LivreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    @Autowired
    private EmpruntService empruntService;

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private LivreService livreService;

    @GetMapping
    public String liste(Model model) {
        empruntService.mettreAJourRetards();
        model.addAttribute("emprunts", empruntService.getAllEmprunts());
        return "emprunts/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("emprunt", new Emprunt());
        model.addAttribute("etudiants", etudiantService.getAllEtudiants());
        model.addAttribute("livres", livreService.getAllLivres());
        return "emprunts/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@ModelAttribute Emprunt emprunt,
                               RedirectAttributes redirectAttributes) {
        try {
            empruntService.creerEmprunt(emprunt);
            redirectAttributes.addFlashAttribute("success", "Emprunt créé avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/emprunts";
    }

    @GetMapping("/retourner/{id}")
    public String retourner(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        empruntService.retournerLivre(id);
        redirectAttributes.addFlashAttribute("success", "Livre retourné avec succès !");
        return "redirect:/emprunts";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        empruntService.deleteEmprunt(id);
        redirectAttributes.addFlashAttribute("success", "Emprunt supprimé !");
        return "redirect:/emprunts";
    }
}