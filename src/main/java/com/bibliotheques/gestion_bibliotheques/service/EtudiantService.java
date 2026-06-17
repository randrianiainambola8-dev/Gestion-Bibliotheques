package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.repository.EmpruntRepository;
import com.bibliotheques.gestion_bibliotheques.repository.EtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.bibliotheques.gestion_bibliotheques.repository.ReservationRepository;
import javax.naming.directory.Attributes;
import javax.naming.directory.Attribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.NamingException;
import java.util.Hashtable;

@Service
public class EtudiantService {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    // ─────────────────────────────────────────────────
    // Récupérer tous les étudiants
    // ─────────────────────────────────────────────────

    public List<Etudiant> getAllEtudiants() {
        return etudiantRepository.findAll();
    }

    // ─────────────────────────────────────────────────
    // Récupérer un étudiant par ID
    // ─────────────────────────────────────────────────

    public Etudiant getEtudiantById(Long id) {
        return etudiantRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
    }

    // ─────────────────────────────────────────────────
    // Sauvegarder un étudiant (création ou modification)
    // ─────────────────────────────────────────────────

    public void saveEtudiant(Etudiant etudiant) {
        if (etudiant.getIdEtudiant() == null) {
            // Création : vérifier que l'email n'existe pas
            if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
                throw new RuntimeException("Cet email existe déjà !");
            }
        } else {
            // Modification : vérifier seulement si l'email appartient à un AUTRE étudiant
            Etudiant ancien = etudiantRepository.findById(etudiant.getIdEtudiant())
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
            if (!ancien.getEmail().equals(etudiant.getEmail())
                    && etudiantRepository.existsByEmail(etudiant.getEmail())) {
                throw new RuntimeException("Cet email existe déjà !");
            }
        }

        // if (!isDomainValid(etudiant.getEmail())) {
        //     throw new RuntimeException("Le domaine de l'email n'est pas valide !");
        // }

        etudiantRepository.save(etudiant);
    }

    // ─────────────────────────────────────────────────
    // Changer le statut actif/inactif d'un étudiant
    // (utilisé pour les actions groupées — n'exécute pas
    //  la vérification d'email unique inutilement)
    // ─────────────────────────────────────────────────

    public void changerStatut(Long id, boolean actif) {
        Etudiant etudiant = etudiantRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé : " + id));
        etudiant.setActif(actif);
        etudiantRepository.save(etudiant);
    }

    // ─────────────────────────────────────────────────
    // Supprimer un étudiant
    // ─────────────────────────────────────────────────

    public void deleteEtudiant(Long id) {
        Etudiant etudiant = getEtudiantById(id);

        long nbEmprunts = empruntRepository.countByEtudiant(etudiant);
        if (nbEmprunts > 0) {
            throw new RuntimeException(
                "Impossible de supprimer cet étudiant car il a "
                + nbEmprunts + " emprunt(s) enregistré(s) !"
            );
        }

        long nbReservations = reservationRepository.countByEtudiant(etudiant);
        if (nbReservations > 0) {
            throw new RuntimeException(
                "Impossible de supprimer " + etudiant.getNomEtudiant()
                + " car il a " + nbReservations + " réservation(s) enregistrée(s) !"
            );
        }

        etudiantRepository.deleteById(id);
    }

    // ─────────────────────────────────────────────────
    // Rechercher par nom
    // ─────────────────────────────────────────────────

    public List<Etudiant> searchEtudiants(String nom) {
        return etudiantRepository.findByNomEtudiantContainingIgnoreCase(nom);
    }

    // ─────────────────────────────────────────────────
    // Historique des emprunts d'un étudiant
    // ─────────────────────────────────────────────────

    public List<Emprunt> getHistoriqueEmprunts(Long idEtudiant) {
        Etudiant etudiant = getEtudiantById(idEtudiant);
        return empruntRepository.findByEtudiantOrderByDateEmpruntDesc(etudiant);
    }

    // ─────────────────────────────────────────────────
    // Statistiques d'un étudiant
    // ─────────────────────────────────────────────────

    public Map<String, Object> getStatistiquesEtudiant(Long idEtudiant) {
        List<Emprunt> historique = getHistoriqueEmprunts(idEtudiant);

        long totalEmprunts     = historique.size();
        long empruntsEnCours   = historique.stream().filter(e -> e.getStatut().equals("EN_COURS")).count();
        long empruntsEnRetard  = historique.stream().filter(e -> e.getStatut().equals("EN_RETARD")).count();
        long empruntsRendus    = historique.stream().filter(e -> e.getStatut().equals("RENDU")).count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEmprunts",    totalEmprunts);
        stats.put("empruntsEnCours",  empruntsEnCours);
        stats.put("empruntsEnRetard", empruntsEnRetard);
        stats.put("empruntsRendus",   empruntsRendus);

        return stats;
    }

    // ─────────────────────────────────────────────────
    // Validation DNS du domaine email (désactivée)
    // ─────────────────────────────────────────────────

    public boolean isDomainValid(String email) {
        try {
            String domain = email.substring(email.indexOf("@") + 1);
            Hashtable<String, String> env = new Hashtable<>();
            env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            env.put("com.sun.jndi.dns.timeout.initial", "2000");
            env.put("com.sun.jndi.dns.timeout.retries", "1");
            DirContext ctx = new InitialDirContext(env);
            Attributes attrs = ctx.getAttributes(domain, new String[]{"MX"});
            Attribute attr = attrs.get("MX");
            return attr != null && attr.size() > 0;
        } catch (Exception e) {
            return true; // En cas d'erreur réseau, on laisse passer
        }
    }
}