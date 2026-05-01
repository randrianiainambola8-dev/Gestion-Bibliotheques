package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Livre;
import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.model.Reservation;
import com.bibliotheques.gestion_bibliotheques.repository.EtudiantRepository;
import com.bibliotheques.gestion_bibliotheques.repository.LivreRepository;
import com.bibliotheques.gestion_bibliotheques.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
    }

    @Transactional
    public void creerReservation(Reservation reservation) {
        Long idLivre = reservation.getLivre().getIdLivre();
        Livre livre = livreRepository.findById(idLivre)
            .orElseThrow(() -> new RuntimeException("Livre non trouvé !"));

        Long idEtudiant = reservation.getEtudiant().getIdEtudiant();
        Etudiant etudiant = etudiantRepository.findById(idEtudiant)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé !"));

        reservation.setLivre(livre);
        reservation.setEtudiant(etudiant);
        reservation.setDateReservation(LocalDate.now());
        reservation.setStatut("EN_ATTENTE");

        reservationRepository.save(reservation);
    }

    @Transactional
    public void confirmerReservation(Long id) {
        Reservation reservation = getReservationById(id);
        reservation.setStatut("CONFIRMEE");
        reservationRepository.save(reservation);
    }

    @Transactional
    public void annulerReservation(Long id) {
        Reservation reservation = getReservationById(id);
        reservation.setStatut("ANNULEE");
        reservationRepository.save(reservation);
    }

    @Transactional
    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }
    
    public List<Reservation> searchReservations(String search) {
    return reservationRepository.searchByEtudiantNomOuPrenom(search);
}
}