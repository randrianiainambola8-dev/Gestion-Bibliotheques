package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.service.EtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import com.bibliotheques.gestion_bibliotheques.service.FileStorageService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private FileStorageService fileStorageService;

    // ─────────────────────────────────────────────────
    // Liste & Recherche
    // ─────────────────────────────────────────────────

    @GetMapping
    public String liste(Model model, @RequestParam(required = false) String search) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("etudiants", etudiantService.searchEtudiants(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("etudiants", etudiantService.getAllEtudiants());
        }
        return "etudiants/liste";
    }

    // ─────────────────────────────────────────────────
    // Créer / Modifier
    // ─────────────────────────────────────────────────

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        return "etudiants/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute Etudiant etudiant,
                              BindingResult result,
                              @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                              RedirectAttributes redirectAttributes,
                              Model model) {

        if (result.hasErrors()) {
            return "etudiants/formulaire";
        }

        try {
            if (photoFile != null && !photoFile.isEmpty()) {
                if (etudiant.getIdEtudiant() != null) {
                    Etudiant ancien = etudiantService.getEtudiantById(etudiant.getIdEtudiant());
                    if (ancien.getPhoto() != null) {
                        fileStorageService.supprimerPhoto(ancien.getPhoto());
                    }
                }
                String nomPhoto = fileStorageService.sauvegarderPhoto(photoFile);
                etudiant.setPhoto(nomPhoto);
            } else if (etudiant.getIdEtudiant() != null) {
                Etudiant ancien = etudiantService.getEtudiantById(etudiant.getIdEtudiant());
                etudiant.setPhoto(ancien.getPhoto());
            }

            etudiantService.saveEtudiant(etudiant);
            redirectAttributes.addFlashAttribute("success", "Étudiant sauvegardé avec succès !");
            return "redirect:/etudiants";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "etudiants/formulaire";
        }
    }

    @GetMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", etudiantService.getEtudiantById(id));
        return "etudiants/formulaire";
    }

    // ─────────────────────────────────────────────────
    // Supprimer (unitaire)
    // ─────────────────────────────────────────────────

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Etudiant etudiant = etudiantService.getEtudiantById(id);
            if (etudiant.getPhoto() != null) {
                fileStorageService.supprimerPhoto(etudiant.getPhoto());
            }
            etudiantService.deleteEtudiant(id);
            redirectAttributes.addFlashAttribute("success", "Étudiant supprimé avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/etudiants";
    }

    // ─────────────────────────────────────────────────
    // Supprimer (groupée) — bulk action
    // ─────────────────────────────────────────────────

    @GetMapping("/supprimer-multiple")
    public String supprimerMultiple(
            @RequestParam("ids") List<Long> ids,
            RedirectAttributes redirectAttributes) {

        int supprimes = 0;
        int echoues   = 0;
        StringBuilder msgErreur = new StringBuilder();

        for (Long id : ids) {
            try {
                Etudiant e = etudiantService.getEtudiantById(id);
                if (e.getPhoto() != null) {
                    fileStorageService.supprimerPhoto(e.getPhoto());
                }
                etudiantService.deleteEtudiant(id);
                supprimes++;
            } catch (RuntimeException ex) {
                echoues++;
                msgErreur.append(ex.getMessage()).append(" ");
            }
        }

        if (supprimes > 0) {
            redirectAttributes.addFlashAttribute("success",
                supprimes + " étudiant(s) supprimé(s) avec succès.");
        }
        if (echoues > 0) {
            redirectAttributes.addFlashAttribute("error",
                echoues + " étudiant(s) non supprimé(s) : " + msgErreur.toString().trim());
        }

        return "redirect:/etudiants";
    }

    // ─────────────────────────────────────────────────
    // Changer statut en masse — Activer / Désactiver
    // ─────────────────────────────────────────────────

    @GetMapping("/statut-multiple")
    public String statutMultiple(
            @RequestParam("ids") List<Long> ids,
            @RequestParam("actif") boolean actif,
            RedirectAttributes redirectAttributes) {

        int modifies = 0;

        for (Long id : ids) {
            try {
                etudiantService.changerStatut(id, actif);
                modifies++;
            } catch (RuntimeException ex) {
                // on continue sur les autres
            }
        }

        String action = actif ? "activé(s)" : "désactivé(s)";
        redirectAttributes.addFlashAttribute("success",
            modifies + " étudiant(s) " + action + " avec succès.");

        return "redirect:/etudiants";
    }

    // ─────────────────────────────────────────────────
    // Profil
    // ─────────────────────────────────────────────────

    @GetMapping("/profil/{id}")
    public String profil(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant",   etudiantService.getEtudiantById(id));
        model.addAttribute("historique", etudiantService.getHistoriqueEmprunts(id));
        model.addAttribute("stats",      etudiantService.getStatistiquesEtudiant(id));
        return "etudiants/profil";
    }
}