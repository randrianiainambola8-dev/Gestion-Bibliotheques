package com.bibliotheques.gestion_bibliotheques.repository;

import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long>{
    
    List<Etudiant> findByNomEtudiantContainingIgnoreCase(String nom);
    boolean existsByEmail(String email);
    
    
}
