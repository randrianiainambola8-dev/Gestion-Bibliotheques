package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.service.EmpruntService;
import com.bibliotheques.gestion_bibliotheques.service.EtudiantService;
import com.bibliotheques.gestion_bibliotheques.service.LivreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private LivreService livreService;

    @Autowired
    private EmpruntService empruntService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Mettre à jour les retards avant d'afficher
        empruntService.mettreAJourRetards();

        // Statistiques
        model.addAttribute("totalEtudiants", etudiantService.getAllEtudiants().size());
        model.addAttribute("totalLivres", livreService.getAllLivres().size());
        model.addAttribute("empruntsActifs", empruntService.countEmpruntsActifs());
        model.addAttribute("totalRetards", empruntService.countRetards());

        // Derniers emprunts pour le tableau
        model.addAttribute("dernierEmprunts", empruntService.getAllEmprunts());

        return "dashboard";
    }
}