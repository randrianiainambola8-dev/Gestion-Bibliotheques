
package com.bibliotheques.gestion_bibliotheques.model;

import jakarta.persistence.*;

@Entity
@Table(name="livre")
public class Livre {
    
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long idLivre;
    
    @Column(nullable=false)
    private String titre;
    
    @Column(nullable=false)
    private String auteur;
    
    @Column(unique=true)
    private String isbn;
    
    private String editeur;
    
    private int annee;
    
    @Column(name="categorie")
    private String categorie;
    
    @Column(name="qte_total",nullable=false)
    
    private int qteTotal;
    
    @Column(name="qte_disponible",nullable=false)
   
    private int qteDisponible;

    public Long getIdLivre() {
        return idLivre;
    }

    public void setIdLivre(Long idLivre) {
        this.idLivre = idLivre;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getEditeur() {
        return editeur;
    }

    public void setEditeur(String editeur) {
        this.editeur = editeur;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public int getQteTotal() {
        return qteTotal;
    }

    public void setQteTotal(int qteTotal) {
        this.qteTotal = qteTotal;
    }

    public int getQteDisponible() {
        return qteDisponible;
    }

    public void setQteDisponible(int qteDisponible) {
        this.qteDisponible = qteDisponible;
    }
    
}
