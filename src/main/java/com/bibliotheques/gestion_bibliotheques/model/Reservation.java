package com.bibliotheques.gestion_bibliotheques.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="reservation")

public class Reservation {
    
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long idReservation;
    
    @ManyToOne
    @JoinColumn(name = "id_etudiant", nullable = false)
    private Etudiant etudiant;

    @ManyToOne
    @JoinColumn(name = "id_livre", nullable = false)
    private Livre livre;

    @Column(nullable = false)
    private String statut; // EN_ATTENTE, CONFIRMEE, ANNULEE

    @Column(nullable = false)
    private LocalDate dateReservation;

    public Long getIdReservation() {
        return idReservation;
    }

    public void setIdReservation(Long idReservation) {
        this.idReservation = idReservation;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Livre getLivre() {
        return livre;
    }

    public void setLivre(Livre livre) {
        this.livre = livre;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDate getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDate dateReservation) {
        this.dateReservation = dateReservation;
    }
    
    
    
}
