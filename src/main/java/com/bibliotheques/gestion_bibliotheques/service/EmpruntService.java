package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.model.Livre;
import com.bibliotheques.gestion_bibliotheques.repository.EmpruntRepository;
import com.bibliotheques.gestion_bibliotheques.repository.EtudiantRepository;
import com.bibliotheques.gestion_bibliotheques.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class EmpruntService {

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    public List<Emprunt> getAllEmprunts() {
        return empruntRepository.findAll();
    }

    public Emprunt getEmpruntById(Long id) {
        return empruntRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Emprunt non trouvé"));
    }

    @Transactional
    public void creerEmprunt(Emprunt emprunt) {
        // Recharger le livre complet depuis la BDD
        Long idLivre = emprunt.getLivre().getIdLivre();
        Livre livre = livreRepository.findById(idLivre)
            .orElseThrow(() -> new RuntimeException("Livre non trouvé !"));

        // Recharger l'étudiant complet depuis la BDD
        Long idEtudiant = emprunt.getEtudiant().getIdEtudiant();
        Etudiant etudiant = etudiantRepository.findById(idEtudiant)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé !"));

        // Vérifier disponibilité
        if (livre.getQteDisponible() <= 0) {
            throw new RuntimeException("Ce livre n'est plus disponible !");
        }

        // Remplir l'emprunt
        emprunt.setLivre(livre);
        emprunt.setEtudiant(etudiant);
        emprunt.setDateEmprunt(LocalDate.now());
        emprunt.setStatut("EN_COURS");

        if (emprunt.getDatePrevue() == null) {
            emprunt.setDatePrevue(LocalDate.now().plusDays(14));
        }

        // Diminuer la quantité disponible
        livre.setQteDisponible(livre.getQteDisponible() - 1);
        livreRepository.save(livre);

        empruntRepository.save(emprunt);
    }

    @Transactional
    public void retournerLivre(Long idEmprunt) {
        Emprunt emprunt = getEmpruntById(idEmprunt);

        emprunt.setDateEffective(LocalDate.now());
        emprunt.setStatut("RENDU");

        Livre livre = emprunt.getLivre();
        livre.setQteDisponible(livre.getQteDisponible() + 1);
        livreRepository.save(livre);

        empruntRepository.save(emprunt);
    }

    @Transactional
    public void mettreAJourRetards() {
        List<Emprunt> empruntsEnRetard = empruntRepository.findEmpruntsEnRetard();
        for (Emprunt emprunt : empruntsEnRetard) {
            emprunt.setStatut("EN_RETARD");
            empruntRepository.save(emprunt);
        }
    }

    public List<Emprunt> getEmpruntsEnRetard() {
        return empruntRepository.findByStatut("EN_RETARD");
    }

    public List<Emprunt> getEmpruntsEnCours() {
        return empruntRepository.findByStatut("EN_COURS");
    }

    public long countEmpruntsActifs() {
        return empruntRepository.countByStatut("EN_COURS")
             + empruntRepository.countByStatut("EN_RETARD");
    }

    public long countRetards() {
        return empruntRepository.countByStatut("EN_RETARD");
    }

    @Transactional
    public void deleteEmprunt(Long id) {
        empruntRepository.deleteById(id);
    }
}