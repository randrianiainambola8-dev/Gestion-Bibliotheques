package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.model.Reservation;
import com.bibliotheques.gestion_bibliotheques.service.EtudiantService;
import com.bibliotheques.gestion_bibliotheques.service.LivreService;
import com.bibliotheques.gestion_bibliotheques.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private LivreService livreService;

    @GetMapping
    public String liste(Model model, @RequestParam(required = false) String search) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("reservations", reservationService.searchReservations(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("reservations", reservationService.getAllReservations());
        }
    return "reservations/liste";
}

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("reservation", new Reservation());
        model.addAttribute("etudiants", etudiantService.getAllEtudiants());
        model.addAttribute("livres", livreService.getAllLivres());
        return "reservations/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@ModelAttribute Reservation reservation,
                               RedirectAttributes redirectAttributes) {
        try {
            reservationService.creerReservation(reservation);
            redirectAttributes.addFlashAttribute("success", "Réservation créée avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @GetMapping("/confirmer/{id}")
    public String confirmer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reservationService.confirmerReservation(id);
        redirectAttributes.addFlashAttribute("success", "Réservation confirmée !");
        return "redirect:/reservations";
    }

    @GetMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reservationService.annulerReservation(id);
        redirectAttributes.addFlashAttribute("success", "Réservation annulée !");
        return "redirect:/reservations";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reservationService.deleteReservation(id);
        redirectAttributes.addFlashAttribute("success", "Réservation supprimée !");
        return "redirect:/reservations";
    }
}