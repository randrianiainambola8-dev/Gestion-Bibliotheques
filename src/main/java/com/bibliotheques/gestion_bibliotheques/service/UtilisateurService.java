package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Utilisateur;
import com.bibliotheques.gestion_bibliotheques.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getById(Long id) {
        return utilisateurRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public Utilisateur getByUsername(String username) {
        return utilisateurRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public void saveUtilisateur(Utilisateur utilisateur) {
        if (utilisateur.getId() == null) {
            // Création : mot de passe obligatoire
            if (utilisateur.getPassword() == null || utilisateur.getPassword().isEmpty()) {
                throw new RuntimeException("Le mot de passe est obligatoire !");
            }
            if (utilisateurRepository.findByUsername(utilisateur.getUsername()).isPresent()) {
                throw new RuntimeException("Ce nom d'utilisateur existe déjà !");
            }
            utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        } else {
            // Modification : garder l'ancien mot de passe si vide
            Utilisateur ancien = getById(utilisateur.getId());
            if (utilisateur.getPassword() == null || utilisateur.getPassword().isEmpty()) {
                utilisateur.setPassword(ancien.getPassword());
            } else {
                utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
            }
        }
        utilisateurRepository.save(utilisateur);
    }

    public void deleteUtilisateur(Long id) {
        utilisateurRepository.deleteById(id);
    }

    // ✅ Reset par l'admin
    public void resetPassword(Long id, String nouveauMotDePasse) {
        Utilisateur utilisateur = getById(id);
        utilisateur.setPassword(passwordEncoder.encode(nouveauMotDePasse));
        utilisateurRepository.save(utilisateur);
    }

    // ✅ Changement par l'utilisateur lui-même
    public void changerMotDePasse(String username, String ancien, String nouveau) {
        Utilisateur utilisateur = getByUsername(username);
        if (!passwordEncoder.matches(ancien, utilisateur.getPassword())) {
            throw new RuntimeException("Ancien mot de passe incorrect !");
        }
        utilisateur.setPassword(passwordEncoder.encode(nouveau));
        utilisateurRepository.save(utilisateur);
    }
}