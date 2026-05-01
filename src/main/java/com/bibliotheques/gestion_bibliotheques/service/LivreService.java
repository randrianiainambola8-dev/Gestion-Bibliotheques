package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Livre;
import com.bibliotheques.gestion_bibliotheques.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import com.bibliotheques.gestion_bibliotheques.repository.EmpruntRepository;
import com.bibliotheques.gestion_bibliotheques.repository.ReservationRepository;

@Service
public class LivreService {

    @Autowired
    private LivreRepository livreRepository;
    
    @Autowired
    private EmpruntRepository empruntRepository;
     
    @Autowired
    private ReservationRepository reservationRepository;

    public List<Livre> getAllLivres() {
         List<Livre> livres = livreRepository.findAll();
        System.out.println("==============================");
        System.out.println("NOMBRE DE LIVRES: " + livres.size());
        for (Livre l : livres) {
            System.out.println("  -> " + l.getIdLivre() + " | " + l.getTitre());
        }
        System.out.println("==============================");
        return livres;
       // return livreRepository.findAll();
    }

    public Livre getLivreById(Long id) {
        return livreRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Livre non trouvé"));
    }

    public void saveLivre(Livre livre) {
       
        //Générer ISBN automatiquement si vide
            if (livre.getIsbn() == null || livre.getIsbn().isEmpty()) {

                String isbnAuto = genererISBN();
                livre.setIsbn(isbnAuto);
            }
           // Validation : disponible ne peut pas dépasser total
        if (livre.getQteDisponible() > livre.getQteTotal()) {
            throw new IllegalArgumentException(
                "La quantité disponible (" + livre.getQteDisponible() + 
                ") ne peut pas dépasser le total (" + livre.getQteTotal() + ") !"
            );
        }
        // Validation : total doit être positif
        if (livre.getQteTotal() <= 0) {
            throw new IllegalArgumentException(
                "La quantité totale doit être supérieure à 0 !"
            );
        }
        livreRepository.save(livre);
    }

    public void deleteLivre(Long id) {
        Livre livre = getLivreById(id);
        long nbEmprunts = empruntRepository.countByLivre(livre);
        if (nbEmprunts > 0) {
            throw new RuntimeException(
                "Impossible de supprimer ce livre car il a "
                + nbEmprunts + " emprunt(s) enregistré(s) !"
            );
        }
        
        long nbReservations = reservationRepository.countByLivre(livre);
        if (nbReservations > 0) {
            throw new RuntimeException(
                "Impossible de supprimer \"" + livre.getTitre()
                + "\" car il a " + nbReservations + " réservation(s) enregistrée(s) !"
            );
        }
        livreRepository.deleteById(id);
    }

    public List<Livre> searchByTitre(String titre) {
        return livreRepository.findByTitreContainingIgnoreCase(titre);
    }
    
    public List<Livre> searchGlobal(String keyword) {
         return livreRepository.searchGlobal(keyword);
     }
    private String genererISBN() {
        long timestamp = System.currentTimeMillis(); // unique
        int random = (int)(Math.random() * 1000);

        return "978" + timestamp + random;
}
    
}