package com.bibliotheques.gestion_bibliotheques.repository;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.repository.query.Param;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long>{
    List<Emprunt> findByEtudiant(Etudiant etudiant);
    List<Emprunt> findByStatut(String statut);
    
    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_COURS' AND e.datePrevue < CURRENT_DATE")
    List<Emprunt> findEmpruntsEnRetard();
    
    long countByStatut(String statut);
    List<Emprunt> findByEtudiantOrderByDateEmpruntDesc(Etudiant etudiant);
    long countByEtudiant(Etudiant etudiant);
    
    long countByLivre(Livre livre);
    
    // Ajouter cette méthode dans EmpruntRepository
    @Query("SELECT MONTH(e.dateEmprunt) as mois, COUNT(e) as total FROM Emprunt e WHERE"
            + " YEAR(e.dateEmprunt) = :annee GROUP BY MONTH(e.dateEmprunt) ORDER BY MONTH(e.dateEmprunt)")
    List<Object[]> countEmpruntsParMois(@Param("annee") int annee);
}
