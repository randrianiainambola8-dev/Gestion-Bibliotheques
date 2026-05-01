package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.service.EmpruntService;
import com.bibliotheques.gestion_bibliotheques.service.EtudiantService;
import com.bibliotheques.gestion_bibliotheques.service.LivreService;
import com.bibliotheques.gestion_bibliotheques.service.RapportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Map;

@Controller
@RequestMapping("/rapports")
public class RapportController {

    @Autowired
    private RapportService rapportService;

    @Autowired
    private EmpruntService empruntService;

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private LivreService livreService;

    @GetMapping
    public String rapports(Model model) {
        Map<String, Object> stats = rapportService.getStatistiquesGenerales();
        model.addAttribute("stats", stats);
        model.addAttribute("empruntsEnRetard", empruntService.getEmpruntsEnRetard());
        model.addAttribute("empruntsEnCours", empruntService.getEmpruntsEnCours());
        model.addAttribute("tousLivres", livreService.getAllLivres());
        model.addAttribute("tousEtudiants", etudiantService.getAllEtudiants());
        return "rapports/index";
    }
}