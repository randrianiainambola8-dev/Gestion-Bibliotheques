package com.bibliotheques.gestion_bibliotheques.repository;

import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.model.Livre;
import com.bibliotheques.gestion_bibliotheques.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long>{
    List<Reservation> findByStatut(String statut);
    long countByStatut(String statut);
    
    long countByEtudiant(Etudiant etudiant);
    long countByLivre(Livre livre);
    
    @Query("SELECT r FROM Reservation r WHERE " +
           "LOWER(r.etudiant.nomEtudiant) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.etudiant.prenomEtudiant) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Reservation> searchByEtudiantNomOuPrenom(@Param("search") String search);
}
