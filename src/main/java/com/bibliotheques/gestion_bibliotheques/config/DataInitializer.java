package com.bibliotheques.gestion_bibliotheques.config;

import com.bibliotheques.gestion_bibliotheques.model.Utilisateur;
import com.bibliotheques.gestion_bibliotheques.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner{
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

   
        @Override
    public void run(String... args) throws Exception {
        if (utilisateurRepository.count() == 0) {
            // Créer admin
            Utilisateur admin = new Utilisateur();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            admin.setActif(true);
            utilisateurRepository.save(admin);
            System.out.println(">>> Compte admin créé : admin / admin123");

            // Créer bibliothécaire
            Utilisateur biblio = new Utilisateur();
            biblio.setUsername("bibliothecaire");
            biblio.setPassword(passwordEncoder.encode("biblio123"));
            biblio.setRole("ROLE_BIBLIOTHECAIRE");
            biblio.setActif(true);
            utilisateurRepository.save(biblio);
            System.out.println(">>> Compte bibliothécaire créé : bibliothecaire / biblio123");
        }
    }
    
}
