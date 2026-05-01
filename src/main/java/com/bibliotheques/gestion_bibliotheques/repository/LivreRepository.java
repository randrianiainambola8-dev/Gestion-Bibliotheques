package com.bibliotheques.gestion_bibliotheques.repository;

import com.bibliotheques.gestion_bibliotheques.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface LivreRepository extends JpaRepository<Livre, Long>  {
    List<Livre> findByTitreContainingIgnoreCase(String titre);
    List<Livre> findByAuteurContainingIgnoreCase(String auteur);
    List<Livre> findByQteDisponibleGreaterThan(int qte);
    
    @Query("SELECT l FROM Livre l WHERE " +
           "LOWER(l.titre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.auteur) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.categorie) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "CAST(l.annee AS string) LIKE CONCAT('%', :keyword, '%')")
    List<Livre> searchGlobal(@Param("keyword") String keyword);
    
   
}
