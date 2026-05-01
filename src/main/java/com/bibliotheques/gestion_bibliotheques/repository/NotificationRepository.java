package com.bibliotheques.gestion_bibliotheques.repository;

import com.bibliotheques.gestion_bibliotheques.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    //List<Notification> findByType(String type);
    //List<Notification> findByEtudiant_IdEtudiant(Long idEtudiant);
    
    // Tri par date décroissante pour afficher les plus récentes en premier
    @Query("SELECT n FROM Notification n ORDER BY n.dateEnvoi DESC")
    List<Notification> findAllOrderByDateEnvoiDesc();
}
