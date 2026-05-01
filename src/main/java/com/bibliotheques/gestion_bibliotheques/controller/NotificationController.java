package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.service.EmpruntService;
import com.bibliotheques.gestion_bibliotheques.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private EmpruntService empruntService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("notifications",
            notificationService.getAllNotifications());
        model.addAttribute("empruntsEnRetard",
            empruntService.getEmpruntsEnRetard());
        return "notifications/liste";
    }

    // Envoyer notification pour UN emprunt
    @GetMapping("/envoyer/{idEmprunt}")
    public String envoyerNotification(@PathVariable Long idEmprunt,
                                       RedirectAttributes redirectAttributes) {
        try {
            Emprunt emprunt = empruntService.getEmpruntById(idEmprunt);
            notificationService.envoyerNotificationRetard(emprunt);
            redirectAttributes.addFlashAttribute("success",
                "Email envoyé avec succès à " + emprunt.getEtudiant().getEmail() + " !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Erreur envoi email : " + e.getMessage());
        }
        return "redirect:/notifications";
    }

    // Envoyer notifications pour TOUS les retards
    @GetMapping("/envoyer-tous")
    public String envoyerTous(RedirectAttributes redirectAttributes) {
        try {
            List<Emprunt> retards = empruntService.getEmpruntsEnRetard();
            if (retards.isEmpty()) {
                redirectAttributes.addFlashAttribute("success",
                    "Aucun emprunt en retard — aucun email envoyé.");
            } else {
                for (Emprunt emprunt : retards) {
                    notificationService.envoyerNotificationRetard(emprunt);
                }
                redirectAttributes.addFlashAttribute("success",
                    retards.size() + " email(s) de retard envoyé(s) avec succès !");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Erreur : " + e.getMessage());
        }
        return "redirect:/notifications";
    }

    // Supprimer une notification
    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        notificationService.deleteNotification(id);
        redirectAttributes.addFlashAttribute("success",
            "Notification supprimée avec succès !");
        return "redirect:/notifications";
    }

    // Supprimer tout l'historique
    @GetMapping("/supprimer-tout")
    public String supprimerTout(RedirectAttributes redirectAttributes) {
        try {
            notificationService.deleteAllNotifications();
            redirectAttributes.addFlashAttribute("success",
                "Historique des notifications effacé !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Erreur : " + e.getMessage());
        }
        return "redirect:/notifications";
    }
}