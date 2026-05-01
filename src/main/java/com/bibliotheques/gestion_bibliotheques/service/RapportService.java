package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.repository.EmpruntRepository;
import com.bibliotheques.gestion_bibliotheques.repository.EtudiantRepository;
import com.bibliotheques.gestion_bibliotheques.repository.LivreRepository;
import com.bibliotheques.gestion_bibliotheques.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class RapportService {

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    public Map<String, Object> getStatistiquesGenerales() {
        Map<String, Object> stats = new HashMap<>();

        // Étudiants
        stats.put("totalEtudiants", etudiantRepository.count());
        stats.put("etudiantsActifs", etudiantRepository.findAll()
            .stream().filter(e -> e.isActif()).count());

        // Livres
        stats.put("totalLivres", livreRepository.count());
        stats.put("livresDisponibles", livreRepository
            .findByQteDisponibleGreaterThan(0).size());

        // Emprunts
        stats.put("totalEmprunts", empruntRepository.count());
        stats.put("empruntsEnCours", empruntRepository.countByStatut("EN_COURS"));
        stats.put("empruntsEnRetard", empruntRepository.countByStatut("EN_RETARD"));
        stats.put("empruntsRendus", empruntRepository.countByStatut("RENDU"));

        // Réservations
        stats.put("totalReservations", reservationRepository.count());
        stats.put("reservationsEnAttente", reservationRepository.countByStatut("EN_ATTENTE"));
        stats.put("reservationsConfirmees", reservationRepository.countByStatut("CONFIRMEE"));

        return stats;
    }
}