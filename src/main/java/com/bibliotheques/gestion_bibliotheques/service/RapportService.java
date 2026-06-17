package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.repository.EmpruntRepository;
import com.bibliotheques.gestion_bibliotheques.repository.EtudiantRepository;
import com.bibliotheques.gestion_bibliotheques.repository.LivreRepository;
import com.bibliotheques.gestion_bibliotheques.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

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

        // ── Statistiques mensuelles (année en cours) ──────────────────────────
        int annee = LocalDate.now().getYear();
        String[] nomsmoiss = {"Jan","Fév","Mar","Avr","Mai","Jun",
                              "Jul","Aoû","Sep","Oct","Nov","Déc"};

        long[] empruntsMensuels = new long[12]; // index 0 = Janvier
        List<Object[]> rows = empruntRepository.countEmpruntsParMois(annee);
        for (Object[] row : rows) {
            int mois = ((Number) row[0]).intValue();   // 1-12
            long total = ((Number) row[1]).longValue();
            empruntsMensuels[mois - 1] = total;
        }

        // Calculs utiles pour les highlights
        long maxMensuel = Arrays.stream(empruntsMensuels).max().orElse(0);
        int moisPic = 0;
        for (int i = 0; i < 12; i++) {
            if (empruntsMensuels[i] == maxMensuel) { moisPic = i; break; }
        }
        long totalAnnee = Arrays.stream(empruntsMensuels).sum();
        double moyenne = totalAnnee > 0 ? (double) totalAnnee / 12 : 0;

        stats.put("empruntsMensuels",   empruntsMensuels);
        stats.put("nomsmoiss",          nomsmoiss);
        stats.put("anneeEnCours",       annee);
        stats.put("moisPicLabel",       nomsmoiss[moisPic]);
        stats.put("empruntsMoisPic",    maxMensuel);
        stats.put("totalEmpruntsAnnee", totalAnnee);
        stats.put("moyenneMensuelle",   String.format("%.1f", moyenne));

        return stats;
    }
}