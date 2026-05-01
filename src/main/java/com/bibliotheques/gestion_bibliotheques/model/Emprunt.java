package com.bibliotheques.gestion_bibliotheques.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="emprunt")

public class Emprunt {
    
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long idEmprunt;
    
    @ManyToOne
    @JoinColumn(name="id_etudiant" , nullable=false)
    private Etudiant etudiant;
    
    @ManyToOne
    @JoinColumn(name="id_livre" , nullable=false)
    private Livre livre;
    
    @Column(nullable=false)
    private String statut; // EN_COURS, RENDU, EN_RETARD
    
    @Column(nullable=false)
    private LocalDate dateEmprunt;
    
    @Column(nullable=false)
    private LocalDate datePrevue;
    
    private LocalDate dateEffective;

    public Long getIdEmprunt() {
        return idEmprunt;
    }

    public void setIdEmprunt(Long idEmprunt) {
        this.idEmprunt = idEmprunt;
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

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(LocalDate dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    public LocalDate getDatePrevue() {
        return datePrevue;
    }

    public void setDatePrevue(LocalDate datePrevue) {
        this.datePrevue = datePrevue;
    }

    public LocalDate getDateEffective() {
        return dateEffective;
    }

    public void setDateEffective(LocalDate dateEffective) {
        this.dateEffective = dateEffective;
    }
     
    public int getJourRetard() {
        if (statut.equals("RENDU") && dateEffective != null) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(datePrevue, dateEffective);
        }
        if (statut.equals("EN_RETARD")) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(datePrevue, LocalDate.now());
        }
        return 0;
    }
    
}
